package se.baummann.entity;

import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private int id;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "member_since", nullable = false)
    private LocalDate memberSince;

    @Column(nullable = false, length = 200)
    private String email;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "membership_type_id", nullable = false)
    private MembershipType membershipType;

    protected Member(){}

    public Member(String firstName, String lastName, LocalDate memberSince,
                  String email, MembershipType membershipType) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.memberSince = memberSince;
        this.email = email;
        this.membershipType = membershipType;
    }

    // getters
    public int getMemberId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getMemberSince() {
        return memberSince;
    }

    public String getEmail() {
        return email;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    // setters
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = membershipType;
    }

}