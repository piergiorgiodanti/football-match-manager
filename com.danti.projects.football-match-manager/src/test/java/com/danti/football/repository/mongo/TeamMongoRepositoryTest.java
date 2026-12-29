package com.danti.football.repository.mongo;

import static org.assertj.core.api.Assertions.*;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.stream.StreamSupport;

import org.bson.Document;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.danti.football.model.Team;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class TeamMongoRepositoryTest {

	private static final String MATCH_MANAGER_DB_NAME = "match-manager";
	private static final String TEAM_COLLECTION_NAME = "team";

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient client;
	private TeamMongoRepository teamRepository;
	private MongoCollection<Document> teamCollection;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());
		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Before
	public void setup() {
		client = new MongoClient(new ServerAddress(serverAddress));
		teamRepository = new TeamMongoRepository(client, MATCH_MANAGER_DB_NAME, TEAM_COLLECTION_NAME);
		MongoDatabase database = client.getDatabase(MATCH_MANAGER_DB_NAME);
		database.drop();
		teamCollection = database.getCollection(TEAM_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(teamRepository.findAll()).isEmpty();
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestTeamToDatabase("1", "a team");
		addTestTeamToDatabase("2", "another team");
		assertThat(teamRepository.findAll())
			.containsExactly(
					new Team("1", "a team"),
					new Team("2", "another team"));
	}

	@Test
	public void testFindByIdNotFound() {
		assertThat(teamRepository.findById("1")).isNull();
	}

	@Test
	public void testFindByIdFound() {
		addTestTeamToDatabase("1", "a team");
		addTestTeamToDatabase("2", "another team");
		assertThat(teamRepository.findById("2"))
			.isEqualTo(new Team("2", "another team"));
	}

	@Test
	public void testSave() {
		Team team = new Team("1", "a team");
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
