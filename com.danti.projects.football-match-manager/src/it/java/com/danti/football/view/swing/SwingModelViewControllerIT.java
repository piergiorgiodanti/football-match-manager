package com.danti.football.view.swing;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;

import com.danti.football.controller.MatchController;
import com.danti.football.controller.TeamController;
import com.danti.football.model.Match;
import com.danti.football.model.Team;
import com.danti.football.repository.mongo.MatchMongoRepository;
import com.danti.football.repository.mongo.TeamMongoRepository;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

@RunWith(GUITestRunner.class)
public class SwingModelViewControllerIT extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	private MongoClient mongoClient;
	private TeamMongoRepository teamRepository;
	private MatchMongoRepository matchRepository;
	private TeamController teamController;
	private MatchController matchController;
	private FrameFixture window;

	private static final String MATCH_MANAGER_DB_NAME = "match-manager";
	private static final String TEAM_COLLECTION_NAME = "team";
	private static final String MATCH_COLLECTION_NAME = "match";

	private static final String HOME_TEAM_ID = "1";
	private static final String AWAY_TEAM_ID = "2";

	@Override
	protected void onSetUp() throws Exception {
		mongoClient = new MongoClient(
				new ServerAddress(
					mongo.getHost(),
					mongo.getFirstMappedPort()));
		mongoClient.getDatabase(MATCH_MANAGER_DB_NAME).drop();
		teamRepository = new TeamMongoRepository(
				mongoClient, MATCH_MANAGER_DB_NAME, TEAM_COLLECTION_NAME);
		matchRepository = new MatchMongoRepository(
				mongoClient, MATCH_MANAGER_DB_NAME, MATCH_COLLECTION_NAME);
		window = new FrameFixture(robot(), GuiActionRunner.execute(() -> {
			MatchManagerSwingView managerSwingView = new MatchManagerSwingView();
			teamController = new TeamController(managerSwingView, teamRepository);
			matchController = new MatchController(managerSwingView, teamRepository, matchRepository);
			managerSwingView.setTeamController(teamController);
			managerSwingView.setMatchController(matchController);
			return managerSwingView;
		}));
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test @GUITest
	public void testAddTeam() {
		window.textBox("teamIdTextBox").enterText("1");
		window.textBox("teamNameTextBox").enterText("team");
		window.button(JButtonMatcher.withText("Add team")).click();
		assertThat(teamRepository.findById("1"))
			.isEqualTo(new Team("1", "team"));
	}

	@Test @GUITest
	public void testAddMatch() {
		teamRepository.save(new Team(HOME_TEAM_ID, "a team"));
		teamRepository.save(new Team(AWAY_TEAM_ID, "another team"));
		GuiActionRunner.execute(() -> teamController.allTeams());
		window.comboBox("homeTeamComboBox").selectItem(0);
		window.comboBox("awayTeamComboBox").selectItem(1);
		window.textBox("homeScoreTextBox").enterText("1");
		window.textBox("awayScoreTextBox").enterText("2");
		window.textBox("matchIdTextBox").enterText("1");
		window.button(JButtonMatcher.withText("Add match")).click();
		assertThat(matchRepository.findById("1"))
			.isEqualTo(new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2));
	}

	@Test @GUITest
	public void testDeleteMatch() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		matchRepository.save(match);
		GuiActionRunner.execute(() -> matchController.allMatches());
		window.list("matchList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete selected")).click();
		assertThat(matchRepository.findById("1"))
			.isNull();
	}

}
