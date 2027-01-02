package com.danti.football.app.swing;

import java.awt.EventQueue;
import java.util.concurrent.Callable;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.danti.football.controller.MatchController;
import com.danti.football.controller.TeamController;
import com.danti.football.repository.mongo.MatchMongoRepository;
import com.danti.football.repository.mongo.TeamMongoRepository;
import com.danti.football.view.swing.MatchManagerSwingView;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class MatchManagerSwingApp implements Callable<Void> {

	@Option(names = { "--mongo-host" }, description = "MongoDB host address")
	private String mongoHost = "localhost";

	@Option(names = { "--mongo-port" }, description = "MongoDB host port")
	private int mongoPort = 27017;

	@Option(names = { "--db-name" }, description = "Database name")
	private String databaseName = "match-manager";

	@Option(names = { "--db-team-collection" }, description = "Team collection name")
	private String teamCollectionName = "team";

	@Option(names = { "--db-match-collection" }, description = "Match collection name")
	private String matchCollectionName = "match";

	public static void main(String[] args) {
		new CommandLine(new MatchManagerSwingApp()).execute(args);
	}

	@Override
	public Void call() throws Exception {
		EventQueue.invokeLater(() -> {
			try {
				MongoClient client = new MongoClient(new ServerAddress(mongoHost, mongoPort));
				TeamMongoRepository teamRepository = new TeamMongoRepository(client, databaseName, teamCollectionName);
				MatchMongoRepository matchRepository = new MatchMongoRepository(client, databaseName,
						matchCollectionName);
				MatchManagerSwingView managerSwingView = new MatchManagerSwingView();
				TeamController teamController = new TeamController(managerSwingView, teamRepository);
				MatchController matchController = new MatchController(managerSwingView, teamRepository,
						matchRepository);
				managerSwingView.setTeamController(teamController);
				managerSwingView.setMatchController(matchController);
				managerSwingView.setVisible(true);
				teamController.allTeams();
				matchController.allMatches();
			} catch (Exception e) {
				Logger.getLogger(MatchManagerSwingApp.class.getName()).log(Level.SEVERE, "Exception", e);
			}
		});
		return null;
	}

}
