package se.baummann.service;


import se.baummann.entity.Member;
import se.baummann.entity.MembershipType;
import se.baummann.repo.MemberRepository;
import se.baummann.repo.MembershipTypeRepository;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Service layer that handles members
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService() {
        this.memberRepository = new MemberRepository();

    }

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;

    }

    public Member createMember(String firstName, String lastName,
                               String email, MembershipType membershipType) {
        // Validation (can be expanded as needed)
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("Du måste ange ett förnamn");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Du måste ange ett efternamn");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Du måste ange en e-postadress");
        }

        // If caller did not supply a type (e.g. tests or legacy code), default to Standard
        if (membershipType == null) {
            MembershipTypeRepository membershipTypeRepo = new MembershipTypeRepository();
            MembershipType standardFromDb = membershipTypeRepo.findAll().stream()
                    .filter(mt -> "Standard".equals(mt.getType()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Medlemsnivån hittades inte"));

            // Reference existing row by id so Hibernate does not try to insert a new MembershipType
            membershipType = new MembershipType(standardFromDb.getId());
        } else if (membershipType.getId() != 0) {
            // If a persisted type is supplied (like from UI), create a reference
            membershipType = new MembershipType(membershipType.getId());
        }

        Member member = new Member(firstName, lastName, LocalDate.now(), email, membershipType);
        memberRepository.save(member);
        return member;

    }

    public BigDecimal getTotalMemberFees() {
        return BigDecimal.ZERO;

    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();

    }

    public List<Member> searchMembers(String search) {
        return memberRepository.findByName(search);

    }

    public Member getMemberById(int memberId) {
        return memberRepository.findById(memberId).orElse(null);

    }

    public void updateMember(int memberId, String firstName, String lastName, String email) {
        Member member = getMemberById(memberId);
        if (member != null) {
            member.setFirstName(firstName);
            member.setLastName(lastName);
            member.setEmail(email);
            memberRepository.update(member);

        }

    }

}