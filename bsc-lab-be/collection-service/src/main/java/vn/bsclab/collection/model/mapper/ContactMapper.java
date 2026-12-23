package vn.bsclab.collection.model.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import vn.bsclab.collection.entity.Contact;
import vn.bsclab.collection.model.response.ContactResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ContactMapper {

    ContactResponse toResponse(Contact contact);
}
