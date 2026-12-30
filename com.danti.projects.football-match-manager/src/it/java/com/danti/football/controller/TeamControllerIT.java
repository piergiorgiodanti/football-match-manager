package com.danti.football.controller;

import static org.mockito.Mockito.verify;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testcontainers.containers.MongoDBContainer;

import java.util.Arrays;

import com.danti.football.model.Team;
import com.danti.football.repository.mongo.TeamMongoRepository;
import com.danti.football.view.MatchManagerView;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

public class TeamControllerIT {

	private static final String MATCH_MANAGER_DB_NAME = "match-manager";
	private static final String TEAM_COLLECTION_NAME = "team";

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	@Mock
	private MatchManagerView managerView;

	private MongoClient client;
	private TeamMongoRepository teamRepository;
	private TeamController teamController;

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
		client.getDatabase(MATCH_MANAGER_DB_NAME).drop();
		teamController = new TeamController(managerView, teamRepository);
	}

	@After
	public void tearDown() throws Exception {
		client.close();
		closeable.close();
	}

	@Test
	public void testAllTeams() {
		Team team = new Team("1", "team");
		teamRepository.save(team);
		teamController.allTeams();
		verify(managerView).showAllTeams(Arrays.asList(team));
	}

	@Test
	public void testNewTeam() {
		Team team = new Team("1", "team");
		teamController.newTeam(team);
		verify(managerView).teamAdded(team);
	}

}
