package dk.greenhour.mapper;

import dk.greenhour.domain.user.User;
import dk.greenhour.dto.user.UserDTO;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    /** CreateRequest → new User entity (password hashing handled in service) */
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "passwordHash", ignore = true)   // set in service after hashing
    @Mapping(target = "devices",      ignore = true)
    @Mapping(target = "deviceGroups", ignore = true)
    @Mapping(target = "createdAt",    ignore = true)
    @Mapping(target = "updatedAt",    ignore = true)
    @Mapping(target = "preferenceMode", source = "preferenceMode",
             nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_DEFAULT)
    User toEntity(UserDTO.CreateRequest dto);

    /** User entity → Response DTO */
    UserDTO.Response toResponse(User user);

    /** Apply UpdateRequest patch onto existing entity (null fields are ignored) */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "email",        ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "devices",      ignore = true)
    @Mapping(target = "deviceGroups", ignore = true)
    @Mapping(target = "createdAt",    ignore = true)
    @Mapping(target = "updatedAt",    ignore = true)
    void applyUpdate(UserDTO.UpdateRequest dto, @MappingTarget User user);
}
