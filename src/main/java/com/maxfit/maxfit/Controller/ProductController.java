package com.maxfit.maxfit.Controller;

import com.maxfit.maxfit.DTO.ProductRequest;
import com.maxfit.maxfit.DTO.ProductResponse;
import com.maxfit.maxfit.services.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService svc;

    public ProductController(ProductService svc) {
        this.svc = svc;
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long category
    ) {
        return ResponseEntity.ok(svc.list(page, size, q,category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getOne(@PathVariable Long id) {
        return svc.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/featured")
    public List<ProductResponse> getFeaturedProducts() {
        return svc.getFeaturedProducts();
    }


    @PostMapping
   @PreAuthorize("hasRole('ADMIN')")

   public ResponseEntity<ProductResponse> post(@RequestBody ProductRequest req){
        ProductResponse p = svc.create(req);
        return ResponseEntity.ok(p);
   }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest req) {
        ProductResponse p = svc.update(id, req);
        return ResponseEntity.ok(p);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        svc.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/featured")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> path(@PathVariable Long id){
       ProductResponse p =  svc.toggleFeatured(id);
       return ResponseEntity.ok(p);
    }

}
