package ee.taltech.iti0302.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import ee.taltech.iti0302.config.LoginResponse;
import ee.taltech.iti0302.controller.employee.EmployeeResponseDto;
import ee.taltech.iti0302.controller.organization.CreateOrganizationRequest;
import ee.taltech.iti0302.controller.organization.OrganizationLoginRequest;
import io.jsonwebtoken.Jwts;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ee.taltech.iti0302.controller.organization.OrganizationResponseDto;
import ee.taltech.iti0302.exception.EntityExistsException;
import ee.taltech.iti0302.exception.WrongLoginCredentialsException;
import ee.taltech.iti0302.mapper.OrganizationMapper;
import ee.taltech.iti0302.repository.organization.Organization;
import ee.taltech.iti0302.repository.organization.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    
    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;
    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;
    private final SecretKey key;
    private static final String ENTITYNOTFOUNDEXCEPTION = "Organization not found";

    public OrganizationResponseDto getOrganization(Integer id) {
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));

        return organizationMapper.mapToDto(organization);
    }

    public List<OrganizationResponseDto> getOrganizations() {
        List<Organization> organizations = organizationRepository.findAll();

        return organizationMapper.mapToDto(organizations);
    }

    @Transactional
    public boolean createOrganization(CreateOrganizationRequest request) {
        Organization organization = organizationMapper.toEntity(request);
        if (organizationRepository.findByName(organization.getName()).isPresent()) {
            throw new EntityExistsException("Name already in use");
        }

        organization.setPassword(passwordEncoder.encode(organization.getPassword()));
        organizationRepository.save(organization);

        return true;
    }

    public void deleteOrganization(Integer id, Authentication authentication) {
        checkOwner(id, authentication);
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));

        organizationRepository.delete(organization);
    }

    public void updateOrganization(Integer id, OrganizationResponseDto updates, Authentication authentication) {
        checkOwner(id, authentication);
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        organizationMapper.updateEntityFromDto(updates, organization);

        organizationRepository.save(organization);
    }

    public LoginResponse login(OrganizationLoginRequest request) {
        Organization organization = organizationRepository.findByName(request.getName())
                .orElseThrow(WrongLoginCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), organization.getPassword())) {
            throw new WrongLoginCredentialsException();
        }

        String token = generateToken(organization);
        return new LoginResponse(token);
    }

    private String generateToken(Organization organization) {
        return Jwts.builder()
                .subject(organization.getName())
                .claims(Map.of(
                        "organizationId", organization.getId(),
                        "role", "organization"
                ))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(key)
                .compact();
    }

    public OrganizationResponseDto getOrganizationByName(String name) {
        Organization organization = organizationRepository.findByName(name)
                .orElseThrow(() -> new EntityExistsException(ENTITYNOTFOUNDEXCEPTION));
        return organizationMapper.mapToDto(organization);
    }

    protected void checkOwner(Integer id, Authentication authentication) {
        Organization loggedInOrganization = organizationRepository.findByName(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        Integer loggedInId = loggedInOrganization.getId();
        if (!id.equals(loggedInId)) {
            throw new AccessDeniedException("Access denied!");
        }
    }

    protected void checkEmployeeInOrganization(Integer employeeId, Authentication authentication) {
        EmployeeResponseDto employee = employeeService.getEmployee(employeeId);
        Organization loggedInOrganization = organizationRepository.findByName(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        Integer loggedInId = loggedInOrganization.getId();
        if (!employee.getId().equals(loggedInId)) {
            throw new AccessDeniedException("Access denied!");
        }
    }
    
}
