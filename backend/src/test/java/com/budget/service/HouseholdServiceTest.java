package com.budget.service;

import com.budget.entity.Household;
import com.budget.entity.User;
import com.budget.repository.HouseholdMemberRepository;
import com.budget.repository.HouseholdRepository;
import com.budget.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HouseholdServiceTest {
    private final HouseholdRepository households = mock(HouseholdRepository.class);
    private final HouseholdMemberRepository members = mock(HouseholdMemberRepository.class);
    private final HouseholdService service = new HouseholdService(households, members, mock(UserRepository.class));

    @Test
    void nonMemberCannotReadHouseholdMembers() {
        User outsider = mock(User.class);
        Household household = new Household("Private home", mock(User.class));
        when(households.findById(44L)).thenReturn(Optional.of(household));
        when(members.existsByHouseholdAndUser(household, outsider)).thenReturn(false);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.listMembers(outsider, 44L));

        assertEquals(403, error.getStatusCode().value());
        verify(members, never()).findAllByHousehold(any());
    }
}
