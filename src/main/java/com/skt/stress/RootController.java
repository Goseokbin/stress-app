package com.skt.stress;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RootController {

    @GetMapping("/")
    public ResponseEntity<String> root() {
        // 최소한의 처리로 빠른 응답
        return ResponseEntity.ok("OK");
    }
}

