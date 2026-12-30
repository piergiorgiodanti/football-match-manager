package com.danti.football.controller;

import static org.mockito.Mockito.verify;

import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testcontainers.containers.MongoDBContainer;

import com.danti.football.model.Match;
import com.danti.football.model.Team;
import com.danti.football.repository.mongo.MatchMongoRepository;
import com.danti.football.repository.mongo.TeamMongoRepository;
import com.danti.football.view.MatchManagerView;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

public class MatchControllerIT {

	private static final String HOME_TEAM_ID = "1";
	private static final String AWAY_TEAM_ID = "2";

	private static final String MATCH_MANAGER_DB_NAME = "match-manager";
	private static final String TEAM_COLLECTION_NAME = "team";
	private static final String MATCH_COLLECTION_NAME = "match";

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	@Mock
	private MatchManagerView managerView;

	private MongoClient client;
	private TeamMongoRepository teamRepository;
	private MatchMongoRepository matchRepository;
	private MatchController matchController;

	private Team homeTeam;
	private Team awayTeam;

	private AutoCloseable closeable;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
		client = new MongoClient(
			new ServerAddress(
				mongo.getHost(),
				mongo.getFirstMappedPort()));
		teamRepository = new TeamMongoRepository(
				client, MATCH_MANAGER_DB_NAME, TEAM_COLLECTION_NAME);
		matchRepository = new MatchMongoRepository(
				client, MATCH_MANAGER_DB_NAME, MATCH_COLLECTION_NAME);
		client.getDatabase(MATCH_MANAGER_DB_NAME).drop();
		matchController = new MatchController(managerView, teamRepository, matchRepository);
		homeTeam = new Team(HOME_TEAM_ID, "team 1");
		awayTeam = new Team(AWAY_TEAM_ID, "team 2");
	}

	@After
	public void tearDown() throws Exception {
		client.close();
		closeable.close();
	}

	@Test
	public void testAllMatches() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		matchRepository.save(match);
		matchController.allMatches();
		verify(managerView).showAllMatches(Arrays.asList(match));
	}

	@Test
	public void testNewMatch() {
		teamRepository.save(homeTeam);
		teamRepository.save(awayTeam);
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		matchController.newMatch(match);
		verify(managerView).matchAdded(match);
	}

	@Test
	public void testDeleteMatch() {
		Match matchToDelete = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		matchRepository.save(matchToDelete);
		matchController.deleteMatch(matchToDelete);
		verify(managerView).matchRemoved(matchToDelete);
	}

}
