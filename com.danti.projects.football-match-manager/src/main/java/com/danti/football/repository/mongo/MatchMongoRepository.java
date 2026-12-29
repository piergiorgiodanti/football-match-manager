package com.danti.football.repository.mongo;

import java.util.List;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.danti.football.model.Match;
import com.danti.football.repository.MatchRepository;
import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;

public class MatchMongoRepository implements MatchRepository {

	private final MongoCollection<Document> matchCollection;

	public MatchMongoRepository(MongoClient client, String databaseName, String matchCollectionName) {
		matchCollection = client
				.getDatabase(databaseName)
				.getCollection(matchCollectionName);
	}

	@Override
	public List<Match> findAll() {
		return StreamSupport.
				stream(matchCollection.find().spliterator(), false)
				.map(this::fromDocumentToMatch)
				.toList();
	}

	@Override
	public Match findById(String id) {
		Document d = matchCollection.find(Filters.eq("id", id)).first();
		if (d != null)
			return fromDocumentToMatch(d);
		return null;
	}

	@Override
	public void save(Match match) {
		matchCollection.insertOne(
				new Document()
				.append("id", match.getId())
				.append("homeTeam", match.getHomeTeamId())
				.append("awayTeam", match.getAwayTeamId())
				.append("homeScore", match.getHomeScore())
				.append("awayScore", match.getAwayScore()));
	}

	@Override
	public void delete(String id) {
		matchCollection.deleteOne(Filters.eq("id", id));
	}

	private Match fromDocumentToMatch(Document d) {
		return new Match(
				d.getString("id"),
				d.getString("homeTeam"),
				d.getString("awayTeam"),
				d.getInteger("homeScore"),
				d.getInteger("awayScore"));
	}

}
