package ee.taltech.iti0302.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import ee.taltech.iti0302.config.AuthenticationCheck;
import ee.taltech.iti0302.config.LoginResponse;
import ee.taltech.iti0302.controller.organization.CreateOrganizationRequest;
import ee.taltech.iti0302.controller.organization.OrganizationLoginRequest;
import ee.taltech.iti0302.controller.organization.OrganizationUpdateDto;
import io.jsonwebtoken.Jwts;
import jakarta.persistence.EntityNotFoundException;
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
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationCheck authenticationCheck;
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

    public void deleteOrganization(Integer id) {
        authenticationCheck.checkAuthenticationForOrganizationEndpoints(id);
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));

        organizationRepository.delete(organization);
    }

    public void updateOrganization(Integer id, OrganizationUpdateDto updates) {
        authenticationCheck.checkAuthenticationForOrganizationEndpoints(id);
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ENTITYNOTFOUNDEXCEPTION));
        organizationMapper.updateEntityFromDto(updates, organization);

        if (updates.getPassword() != null && !updates.getPassword().isBlank()) {
            organization.setPassword(passwordEncoder.encode(updates.getPassword()));
        }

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
}
