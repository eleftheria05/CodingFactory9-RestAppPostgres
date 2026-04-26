package gr.aueb.cf.eduapp.service;

import gr.aueb.cf.eduapp.dto.RoleReadOnlyDTO;

import java.util.List;

public interface IRoleService {
    List<RoleReadOnlyDTO> findAllRolesSortedByName();
}
