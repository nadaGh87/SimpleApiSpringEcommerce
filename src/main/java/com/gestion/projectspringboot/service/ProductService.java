package com.gestion.projectspringboot.service;

import com.gestion.projectspringboot.dto.ProductDto;
import com.gestion.projectspringboot.entity.Category;
import com.gestion.projectspringboot.entity.Product;
import com.gestion.projectspringboot.repository.CategoryRepo;
import com.gestion.projectspringboot.repository.ProductRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepo productRepo;
    private final CategoryRepo categoryRepo;

    public ProductService(ProductRepo productRepo, CategoryRepo categoryRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
    }

    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());

        product = productRepo.save(product);

        if (productDto.getCategoryIds() != null && !productDto.getCategoryIds().isEmpty()) {
            List<Category> categories = categoryRepo.findAllById(productDto.getCategoryIds());

            if (product.getCategories() == null) {
                product.setCategories(new ArrayList<>());
            } else {
                product.getCategories().clear();
            }

            for (Category category : categories) {
                product.getCategories().add(category);
                if (category.getProducts() == null) {
                    category.setProducts(new ArrayList<>());
                }
                if (!category.getProducts().contains(product)) {
                    category.getProducts().add(product);
                }

                categoryRepo.save(category);
            }
            product = productRepo.save(product);
        }

        return convertToDto(product);
    }

    public List<ProductDto> getAllProducts() {
        return productRepo.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ProductDto getProductById(Long id) {
        return productRepo.findById(id)
                .map(this::convertToDto)
                .orElse(null);
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        Optional<Product> optionalProduct = productRepo.findById(id);
        if (optionalProduct.isPresent()) {
            Product product = optionalProduct.get();
            product.setName(productDto.getName());
            product.setDescription(productDto.getDescription());
            product.setPrice(productDto.getPrice());
            if (productDto.getCategoryIds() != null) {
                List<Category> newCategories = categoryRepo.findAllById(productDto.getCategoryIds());

                if (product.getCategories() != null) {
                    List<Category> categoriesToRemove = new ArrayList<>(product.getCategories());
                    categoriesToRemove.removeAll(newCategories);

                    for (Category category : categoriesToRemove) {
                        category.getProducts().remove(product);
                        categoryRepo.save(category);
                    }

                    product.getCategories().clear();
                }
                for (Category category : newCategories) {
                    product.getCategories().add(category);

                    if (category.getProducts() == null) {
                        category.setProducts(new ArrayList<>());
                    }
                    if (!category.getProducts().contains(product)) {
                        category.getProducts().add(product);
                    }

                    categoryRepo.save(category);
                }
            }

            product = productRepo.save(product);
            return convertToDto(product);
        }
        return null;
    }

    @Transactional
    public boolean deleteProduct(Long id) {
        Optional<Product> productOpt = productRepo.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();

            if (product.getCategories() != null) {
                for (Category category : new ArrayList<>(product.getCategories())) {
                    category.getProducts().remove(product);
                    categoryRepo.save(category);
                }
                product.getCategories().clear();
            }

            productRepo.deleteById(id);
            return true;
        }
        return false;
    }

    private ProductDto convertToDto(Product product) {
        ProductDto productDto = new ProductDto();
        productDto.setId(product.getId());
        productDto.setName(product.getName());
        productDto.setDescription(product.getDescription());
        productDto.setPrice(product.getPrice());

        if (product.getCategories() != null) {
            productDto.setCategoryIds(product.getCategories().stream()
                    .map(Category::getId)
                    .collect(Collectors.toList()));
        } else {
            productDto.setCategoryIds(new ArrayList<>());
        }

        return productDto;
    }
}