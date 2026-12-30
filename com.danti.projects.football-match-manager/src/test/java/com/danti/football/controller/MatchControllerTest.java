package com.danti.football.controller;

import static org.mockito.Mockito.ignoreStubs;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.danti.football.model.Match;
import com.danti.football.model.Team;
import com.danti.football.repository.MatchRepository;
import com.danti.football.repository.TeamRepository;
import com.danti.football.view.MatchManagerView;

public class MatchControllerTest {

	@Mock
	private TeamRepository teamRepository;

	@Mock
	private MatchRepository matchRepository;

	@Mock
	private MatchManagerView managerView;

	@InjectMocks
	private MatchController matchController;

	private AutoCloseable closeable;

	private static final String HOME_TEAM_ID = "1";

	private static final String AWAY_TEAM_ID = "2";

	private Team homeTeam;

	private Team awayTeam;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
		homeTeam = new Team(HOME_TEAM_ID, "team 1");
		awayTeam = new Team(AWAY_TEAM_ID, "team 2");
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testAllMatches() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		List<Match> matches = Arrays.asList(match);
		when(matchRepository.findAll())
			.thenReturn(matches);
		matchController.allMatches();
		verify(managerView).showAllMatches(matches);
	}

	@Test
	public void testNewMatchWhenValid() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 0, 0);
		when(matchRepository.findById("1"))
			.thenReturn(null);
		when(teamRepository.findById(HOME_TEAM_ID))
			.thenReturn(homeTeam);
		when(teamRepository.findById(AWAY_TEAM_ID))
			.thenReturn(awayTeam);
		matchController.newMatch(match);
		InOrder inOrder = inOrder(matchRepository, managerView);
		inOrder.verify(matchRepository).save(match);
		inOrder.verify(managerView).matchAdded(match);
	}

	@Test
	public void testNewMatchWhenMatchAlreadyExist() {
		Match matchToAdd = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		Match existingMatch = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		when(matchRepository.findById("1"))
			.thenReturn(existingMatch);
		matchController.newMatch(matchToAdd);
		verify(managerView)
			.showMatchError("Already existing match with id 1", existingMatch);
		verifyNoMoreInteractions(ignoreStubs(matchRepository));
	}

	@Test
	public void testNewMatchWhenMatchHasNegativeHomeScore() {
		Match invalidMatch = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, -1, 2);
		when(matchRepository.findById("1"))
			.thenReturn(null);
		matchController.newMatch(invalidMatch);
		verify(managerView)
			.showMatchError("Invalid score in match with id 1", invalidMatch);
		verifyNoMoreInteractions(ignoreStubs(matchRepository));
	}

	@Test
	public void testNewMatchWhenMatchHasNegativeAwayScore() {
		Match invalidMatch = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, -2);
		when(matchRepository.findById("1"))
			.thenReturn(null);
		matchController.newMatch(invalidMatch);
		verify(managerView)
			.showMatchError("Invalid score in match with id 1", invalidMatch);
		verifyNoMoreInteractions(ignoreStubs(matchRepository));
	}

	@Test
	public void testNewMatchWhenTeamsAreTheSame() {
		Match invalidMatch = new Match("1", HOME_TEAM_ID, HOME_TEAM_ID, 1, 2);
		when(matchRepository.findById("1"))
			.thenReturn(null);
		matchController.newMatch(invalidMatch);
		verify(managerView)
			.showMatchError("Home and away teams must be different", invalidMatch);
		verifyNoMoreInteractions(ignoreStubs(matchRepository));
	}

	@Test
	public void testNewMatchWhenHomeTeamDoesNotExist() {
		Match invalidMatch = new Match("1", "-1", AWAY_TEAM_ID, 1, 2);
		when(matchRepository.findById("1"))
			.thenReturn(null);
		when(teamRepository.findById("-1"))
			.thenReturn(null);
		matchController.newMatch(invalidMatch);
		verify(managerView)
			.showMatchError("Home team does not exist", invalidMatch);
		verifyNoMoreInteractions(ignoreStubs(matchRepository));
	}

	@Test
	public void testNewMatchWhenAwayTeamDoesNotExist() {
		Match invalidMatch = new Match("1", HOME_TEAM_ID, "-1", 1, 2);
		when(matchRepository.findById("1"))
			.thenReturn(null);
		when(teamRepository.findById(HOME_TEAM_ID))
			.thenReturn(homeTeam);
		when(teamRepository.findById("-1"))
			.thenReturn(null);
		matchController.newMatch(invalidMatch);
		verify(managerView)
			.showMatchError("Away team does not exist", invalidMatch);
		verifyNoMoreInteractions(ignoreStubs(matchRepository));
	}

	@Test
	public void testDeleteMatchWhenMatchExist() {
		Match matchToDelete = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		when(matchRepository.findById("1"))
			.thenReturn(matchToDelete);
		matchController.deleteMatch(matchToDelete);
		InOrder inOrder = inOrder(matchRepository, managerView);
		inOrder.verify(matchRepository).delete(matchToDelete.getId());
		inOrder.verify(managerView).matchRemoved(matchToDelete);
	}

	@Test
	public void testDeleteMatchWhenMatchDoesNotExist() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		when(matchRepository.findById("1"))
			.thenReturn(null);
		matchController.deleteMatch(match);
		verify(managerView)
			.showMatchError("No existing match with id 1", match);
		verifyNoMoreInteractions(ignoreStubs(matchRepository));
	}

}
