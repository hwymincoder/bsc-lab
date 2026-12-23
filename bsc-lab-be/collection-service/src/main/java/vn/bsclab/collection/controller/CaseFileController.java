package vn.bsclab.collection.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.bsclab.collection.model.response.CaseFilePageResponse;
import vn.bsclab.collection.model.response.CaseFileResponse;
import vn.bsclab.collection.security.CurrentUser;
import vn.bsclab.collection.service.CaseFileService;

@RestController
@RequestMapping("/api/v1/cases")
@RequiredArgsConstructor
public class CaseFileController {

    private final CaseFileService caseFileService;

    @GetMapping
    public CaseFilePageResponse search(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal Jwt jwt) {
        return caseFileService.search(keyword, page, size, CurrentUser.from(jwt));
    }

    @GetMapping("/{caseId}")
    public CaseFileResponse getById(@PathVariable String caseId, @AuthenticationPrincipal Jwt jwt) {
        return caseFileService.getById(caseId, CurrentUser.from(jwt));
    }
}
