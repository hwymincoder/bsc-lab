package vn.bsclab.collection.service;

import vn.bsclab.collection.model.request.ContactCreateRequest;
import vn.bsclab.collection.model.response.ContactResponse;
import vn.bsclab.collection.security.CurrentUser;

public interface ContactService {

    ContactResponse create(String caseId, ContactCreateRequest request, CurrentUser user);
}
