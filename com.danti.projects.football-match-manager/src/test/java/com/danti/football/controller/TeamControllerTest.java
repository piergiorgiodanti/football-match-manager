package com.danti.football.controller;

import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.danti.football.model.Team;
import com.danti.football.repository.TeamRepository;
import com.danti.football.view.MatchManagerView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class TeamControllerTest {

	@Mock
	private TeamRepository teamRepository;

	@Mock
	private MatchManagerView managerView;

	@InjectMocks
	private TeamController teamController;

	private AutoCloseable closeable;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testAllTeams() {
		List<Team> teams = Arrays.asList(new Team("1", "team"));
		when(teamRepository.findAll())
			.thenReturn(teams);
		teamController.allTeams();
		verify(managerView).showAllTeams(teams);
	}

	@Test
	public void testNewTeamWhenTeamDoesNotAlreadyExist() {
		Team team = new Team("1", "team");
		when(teamRepository.findById("1"))
			.thenReturn(null);
		teamController.newTeam(team);
		InOrder inOrder = inOrder(teamRepository, managerView);
		inOrder.verify(teamRepository).save(team);
		inOrder.verify(managerView).teamAdded(team);
	}

	@Test
	public void testNewTeamWhenTeamAlreadyExist() {
		Team teamToAdd = new Team("1", "new team");
		Team existingTeam = new Team("1", "existing team");
		when(teamRepository.findById("1"))
			.thenReturn(existingTeam);
		teamController.newTeam(teamToAdd);
		verify(managerView)
			.showTeamError("Already existing team with id 1", existingTeam);
		verifyNoMoreInteractions(ignoreStubs(teamRepository));
	}

}
