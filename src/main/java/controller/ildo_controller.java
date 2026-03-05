package controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/products")
public class ildo_controller {

    private final Map<Long, ProductResponse> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    // 관리자: 상품 추가
    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody ProductCreateRequest dto) {
        long id = idGen.getAndIncrement();
        ProductResponse resp = new ProductResponse(id, dto.getName(), dto.getPrice());
        store.put(id, resp);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

    // 관리자, 유저: 상품 상세 조회
    @GetMapping("/{product_no}")
    public ResponseEntity<?> getOneProduct(@PathVariable Long product_no) {
        ProductResponse resp = store.get(product_no);
        if (resp == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(resp);
    }

    // 관리자, 유저: 모든 상품 조회
    @GetMapping
    public ResponseEntity<?> getAllProducts() {
        List<ProductResponse> all = new ArrayList<>(store.values());
        return ResponseEntity.ok(all);
    }

    // 관리자: 상품 정보 업데이트 (부분 업데이트 허용)
    @PatchMapping("/{product_no}")
    public ResponseEntity<?> updateProduct(@PathVariable Long product_no, @RequestBody ProductUpdateRequest dto) {
        ProductResponse existing = store.get(product_no);
        if (existing == null) return ResponseEntity.notFound().build();
        if (dto.getName() != null) existing.setName(dto.getName());
        if (dto.getPrice() != null) existing.setPrice(dto.getPrice());
        store.put(product_no, existing);
        return ResponseEntity.ok(existing);
    }

    // 관리자: 상품 삭제
    @DeleteMapping("/{product_no}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long product_no) {
        ProductResponse removed = store.remove(product_no);
        if (removed == null) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

}