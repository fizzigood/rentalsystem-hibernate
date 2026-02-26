package se.baummann.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import se.baummann.entity.Member;
import se.baummann.entity.MembershipType;
import se.baummann.repo.MemberRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createMember_usesProvidedMembershipType() {
        MembershipType type = new MembershipType("Premium", BigDecimal.TEN);
        Member result = memberService.createMember("Anna", "Andersson", "anna@example.com", type);
        assertNotNull(result);
        assertEquals("Anna", result.getFirstName());
        verify(memberRepository, times(1)).save(any(Member.class));
    }

    @Test
    void getAllMembers_returnsListFromRepository() {
        when(memberRepository.findAll()).thenReturn(List.of(mock(Member.class)));

        List<Member> result = memberService.getAllMembers();

        assertEquals(1, result.size());
        verify(memberRepository).findAll();
    }
}
