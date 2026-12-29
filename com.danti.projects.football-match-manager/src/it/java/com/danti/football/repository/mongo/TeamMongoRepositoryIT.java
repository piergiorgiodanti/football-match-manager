package com.danti.football.repository.mongo;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import java.util.stream.StreamSupport;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.danti.football.model.Team;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class TeamMongoRepositoryIT {

	private static final String MATCH_MANAGER_DB_NAME = "match-manager";
	private static final String TEAM_COLLECTION_NAME = "team";

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	private MongoClient client;
	private TeamMongoRepository teamRepository;
	private MongoCollection<Document> teamCollection;

	@Before
	public void setup() {
		client = new MongoClient(
			new ServerAddress(
				mongo.getHost(),
				mongo.getFirstMappedPort()));
		teamRepository = new TeamMongoRepository(
				client, MATCH_MANAGER_DB_NAME, TEAM_COLLECTION_NAME);
		MongoDatabase database = client.getDatabase(MATCH_MANAGER_DB_NAME);
		database.drop();
		teamCollection = database.getCollection(TEAM_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testFindAll() {
		addTestTeamToDatabase("1", "a team");
		addTestTeamToDatabase("2", "another team");
		assertThat(teamRepository.findAll())
			.containsExactly(
				new Team("1", "a team"),
				new Team("2", "another team"));
	}

	@Test
	public void testFindById() {
		addTestTeamToDatabase("1", "a team");
		addTestTeamToDatabase("2", "another team");
		assertThat(teamRepository.findById("2"))
			.isEqualTo(new Team("2", "another team"));
	}

	@Test
	public void testSave() {
		Team team = new Team("1", "team");
		teamRepository.save(team);
		assertThat(readAllTeamsFromDatabase())
			.containsExactly(team);
	}

	private void addTestTeamToDatabase(String id, String name) {
		teamCollection.insertOne(
				new Document()
					.append("id", id)
					.append("name", name));
	}

	private List<Team> readAllTeamsFromDatabase() {
		return StreamSupport.
				stream(teamCollection.find().spliterator(), false)
				.map(d -> new Team(d.getString("id"), d.getString("name")))
				.toList();
	}

}
