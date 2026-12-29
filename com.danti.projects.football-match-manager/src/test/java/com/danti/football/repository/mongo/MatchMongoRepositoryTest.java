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

import com.danti.football.model.Match;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class MatchMongoRepositoryTest {

	private static final String MATCH_MANAGER_DB_NAME = "match-manager";
	private static final String MATCH_COLLECTION_NAME = "match";

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient client;
	private MatchMongoRepository matchRepository;
	private MongoCollection<Document> matchCollection;

	private static final String HOME_TEAM_ID = "1";
	private static final String AWAY_TEAM_ID = "2";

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
		matchRepository = new MatchMongoRepository(client, MATCH_MANAGER_DB_NAME, MATCH_COLLECTION_NAME);
		MongoDatabase database = client.getDatabase(MATCH_MANAGER_DB_NAME);
		database.drop();
		matchCollection = database.getCollection(MATCH_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(matchRepository.findAll()).isEmpty();
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestMatchToDatabase("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		addTestMatchToDatabase("2", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 0);
		assertThat(matchRepository.findAll())
			.containsExactly(
					new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2),
					new Match("2", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 0));
	}

	@Test
	public void testFindByIdNotFound() {
		assertThat(matchRepository.findById("1")).isNull();
	}

	@Test
	public void testFindByIdFound() {
		addTestMatchToDatabase("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		addTestMatchToDatabase("2", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 0);
		assertThat(matchRepository.findById("2"))
			.isEqualTo(new Match("2", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 0));
	}

	@Test
	public void testSave() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		matchRepository.save(match);
		assertThat(readAllMatchesFromDatabase())
			.containsExactly(match);
	}

	@Test
	public void testDelete() {
		addTestMatchToDatabase("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		matchRepository.delete("1");
		assertThat(readAllMatchesFromDatabase())
			.isEmpty();
	}

	private void addTestMatchToDatabase(String id, String homeTeamId,
				String awayTeamId, int homeScore, int awayScore) {
		matchCollection.insertOne(
				new Document()
					.append("id", id)
					.append("homeTeam", homeTeamId)
					.append("awayTeam", awayTeamId)
					.append("homeScore", homeScore)
					.append("awayScore", awayScore));
	}

	private List<Match> readAllMatchesFromDatabase() {
		return StreamSupport.
				stream(matchCollection.find().spliterator(), false)
				.map(d -> new Match(
							d.getString("id"),
							d.getString("homeTeam"),
							d.getString("awayTeam"),
							d.getInteger("homeScore"),
							d.getInteger("awayScore")))
				.toList();
	}

}
