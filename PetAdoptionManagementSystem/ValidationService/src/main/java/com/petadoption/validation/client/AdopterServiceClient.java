package com.petadoption.validation.client;

import com.petadoption.contracts.dtos.response.AdopterResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "adopter-service", path = "/adopter-service")
public interface AdopterServiceClient {

    @GetMapping("/{id}")
    AdopterResponse getAdopterById(@PathVariable("id") Long id);

    @GetMapping("/email")
    AdopterResponse getAdopterByEmail(@RequestParam("email") String email);

    @GetMapping("/{id}/is-active")
    Boolean isAdopterActive(@PathVariable("id") Long id);
}