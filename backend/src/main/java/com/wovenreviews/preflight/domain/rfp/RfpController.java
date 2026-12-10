package com.wovenreviews.preflight.domain.rfp;

import com.wovenreviews.preflight.domain.rfp.dto.CreateRfpRequest;
import com.wovenreviews.preflight.domain.rfp.dto.RfpResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/rfps")
class RfpController {

    private final RfpService rfpService;

    RfpController(RfpService rfpService) {
        this.rfpService = rfpService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RfpResponse create(@Valid @RequestBody CreateRfpRequest request) {
        return RfpResponse.from(rfpService.createRfp(request));
    }

    @GetMapping
    List<RfpResponse> list() {
        return rfpService.listRfps().stream().map(RfpResponse::from).toList();
    }

    @GetMapping("/{id}")
    RfpResponse get(@PathVariable UUID id) {
        return RfpResponse.from(rfpService.getRfp(id));
    }
}
