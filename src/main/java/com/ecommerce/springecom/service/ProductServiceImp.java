package com.ecommerce.springecom.service;

import java.io.IOException;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.springecom.config.AppConstants;
import com.ecommerce.springecom.exceptions.APIException;
import com.ecommerce.springecom.exceptions.ResourceNotFoundException;
import com.ecommerce.springecom.model.Category;
import com.ecommerce.springecom.model.Product;
import com.ecommerce.springecom.payload.ProductDTO;
import com.ecommerce.springecom.payload.ResponseWrapper;
import com.ecommerce.springecom.repository.CategoryRepository;
import com.ecommerce.springecom.repository.ProductRepository;
import com.ecommerce.springecom.util.AuthUtil;
import com.ecommerce.springecom.util.PaginationValidator;
import com.ecommerce.springecom.util.SortUtils;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ProductServiceImp implements ProductService {

    private ProductRepository productRepository;

    private CategoryRepository categoryRepository;

    private FileService fileService;

    private ModelMapper modelMapper;

    private AuthUtil authUtil;

    @Override
    public ResponseWrapper<ProductDTO> getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);

        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Product.class, sortBy, sortOrder);

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);

        Page<Product> productPage = productRepository.findAll(pageDetails);

        List<ProductDTO> products = productPage.getContent().stream()
            .map(product -> modelMapper.map(product, ProductDTO.class))
            .toList();

        if (products.isEmpty()) {
            throw new ResourceNotFoundException("Products", "pageNumber", pageNumber.longValue());
        }

        ResponseWrapper<ProductDTO> productResponse = new ResponseWrapper<>();
        productResponse.setContent(products);
        productResponse.setLastPage(productPage.isLast());
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        return productResponse;
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", id));
        return modelMapper.map(product, ProductDTO.class);
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO, Long categoryId) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));
        Product existingProduct = productRepository.findByProductName(productDTO.getProductName());
        if (existingProduct != null) {
            throw new APIException("Product with name " + productDTO.getProductName() + " already exists");
        }
        Product product = new Product();
        product.setCategory(category);
        product.setProductName(productDTO.getProductName());
        product.setDescription(productDTO.getDescription());
        product.setImage(AppConstants.DEFAULT_PRODUCT_IMAGE);
        product.setQuantity(productDTO.getQuantity());
        product.setPrice(productDTO.getPrice());
        product.setDiscount(productDTO.getDiscount());
        double specialPrice = calculateSpecialPrice(productDTO.getPrice(), productDTO.getDiscount());
        product.setSpecialPrice(specialPrice);
        Product savedProduct = productRepository.save(product);
        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductDTO ProductDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", id));
        product.setProductName(ProductDTO.getProductName());
        product.setDescription(ProductDTO.getDescription());
        product.setQuantity(ProductDTO.getQuantity());
        product.setPrice(ProductDTO.getPrice());
        product.setDiscount(ProductDTO.getDiscount());
        double specialPrice = calculateSpecialPrice(ProductDTO.getPrice(), ProductDTO.getDiscount());
        product.setSpecialPrice(specialPrice);
        Product updatedProduct = productRepository.save(product);
        return modelMapper.map(updatedProduct, ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", id));
        productRepository.delete(product);
        return modelMapper.map(product, ProductDTO.class);
    }

    @Override
    public ResponseWrapper<ProductDTO> getProductsByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy,
            String sortOrder) {
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);
        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Product.class, sortBy, sortOrder);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);

        Page<Product> productPage = productRepository.findByCategory(category, pageDetails);

        List<ProductDTO> products = productPage.getContent().stream()
            .map(product -> modelMapper.map(product, ProductDTO.class))
            .toList();

        if (products.isEmpty()) {
            throw new ResourceNotFoundException("Products", "pageNumber", pageNumber.longValue());
        }

        ResponseWrapper<ProductDTO> productResponse = new ResponseWrapper<>();
        productResponse.setContent(products);
        productResponse.setLastPage(productPage.isLast());
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        return productResponse;
    }

    @Override
    public ResponseWrapper<ProductDTO> getProductsByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy,
            String sortOrder) {
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);
        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Product.class, sortBy, sortOrder);

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);

        Page<Product> productPage = productRepository.findByProductNameLikeIgnoreCase("%" + keyword + "%", pageDetails);

        List<ProductDTO> products = productPage.getContent().stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        if (products.isEmpty()) {
            throw new ResourceNotFoundException("Products", "pageNumber", pageNumber.longValue());
        }
        ResponseWrapper<ProductDTO> productResponse = new ResponseWrapper<>();
        productResponse.setContent(products);
        productResponse.setLastPage(productPage.isLast());
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        return productResponse;
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        String fileName;
        try {
            fileName = fileService.uploadImage(image, AppConstants.PRODUCT_IMAGE_PATH);
            product.setImage(fileName);
        } catch (IOException e) {
            e.printStackTrace();
        }

        Product updatedProduct = productRepository.save(product);
        return modelMapper.map(updatedProduct, ProductDTO.class);
    }

    @Override
    public ResponseWrapper<ProductDTO> getProductsBySeller(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        // Retrieves products by seller
        PaginationValidator.validatePageNumberAndSize(pageNumber, pageSize);
        Sort sortByAndOrder = SortUtils.getSortByAndOrder(Product.class, sortBy, sortOrder);

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);

        Page<Product> productPage = productRepository.findByUser(authUtil.loggedInUser(), pageDetails);

        List<ProductDTO> products = productPage.getContent().stream()
                .map(product -> modelMapper.map(product, ProductDTO.class))
                .toList();

        if (products.isEmpty()) {
            throw new ResourceNotFoundException("Products", "pageNumber", pageNumber.longValue());
        }
        ResponseWrapper<ProductDTO> productResponse = new ResponseWrapper<>();
        productResponse.setContent(products);
        productResponse.setLastPage(productPage.isLast());
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        return productResponse;
    }

    private double calculateSpecialPrice(double price, double discount) {
        return price - (price * discount / 100.0);
    }

}
