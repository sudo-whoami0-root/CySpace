package onetoone.OrganizationMembers;

import onetoone.Organizations.Organization;
import onetoone.Users.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, Long> {

    Optional<OrganizationMember> findByOrganizationAndUser(Organization organization, User user);

    List<OrganizationMember> findByOrganization(Organization organization);

    List<OrganizationMember> findByUser(User user);

    @Transactional
    void deleteByOrganizationAndUser(Organization organization, User user);

    void deleteByOrganization(Organization organization);
}