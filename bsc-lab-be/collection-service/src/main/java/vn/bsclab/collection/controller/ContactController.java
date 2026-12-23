package vn.bsclab.collection.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vn.bsclab.collection.model.request.ContactCreateRequest;
import vn.bsclab.collection.model.response.ContactResponse;
import vn.bsclab.collection.security.CurrentUser;
import vn.bsclab.collection.service.ContactService;

@RestController
@RequestMapping("/api/v1/cases/{caseId}/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactResponse create(
            @PathVariable String caseId,
            @RequestBody ContactCreateRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return contactService.create(caseId, request, CurrentUser.from(jwt));
    }
}
