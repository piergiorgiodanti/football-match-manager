package com.danti.football.repository.mongo;

import java.util.List;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.danti.football.model.Team;
import com.danti.football.repository.TeamRepository;
import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;

public class TeamMongoRepository implements TeamRepository {

	private final MongoCollection<Document> teamCollection;

	public TeamMongoRepository(MongoClient client, String teamDatabaseName, String teamCollectionName) {
		teamCollection = client
				.getDatabase(teamDatabaseName)
				.getCollection(teamCollectionName);
	}

	@Override
	public List<Team> findAll() {
		return StreamSupport.
				stream(teamCollection.find().spliterator(), false)
				.map(this::fromDocumentToTeam)
				.toList();
	}

	@Override
	public Team findById(String id) {
		Document d = teamCollection.find(Filters.eq("id", id)).first();
		if (d != null)
			return fromDocumentToTeam(d);
		return null;
	}

	private Team fromDocumentToTeam(Document d) {
		return new Team("" + d.get("id"), "" + d.get("name"));
	}

	@Override
	public void save(Team team) {
		teamCollection.insertOne(
				new Document()
				.append("id", team.getId())
				.append("name", team.getName()));
	}

}
