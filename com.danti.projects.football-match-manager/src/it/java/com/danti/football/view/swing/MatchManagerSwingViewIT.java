package com.danti.football.view.swing;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.danti.football.controller.MatchController;
import com.danti.football.controller.TeamController;
import com.danti.football.model.Match;
import com.danti.football.model.Team;
import com.danti.football.repository.mongo.MatchMongoRepository;
import com.danti.football.repository.mongo.TeamMongoRepository;
import com.mongodb.MongoClient;
import com.mongodb.ServerAddress;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

@RunWith(GUITestRunner.class)
public class MatchManagerSwingViewIT extends AssertJSwingJUnitTestCase {

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient mongoClient;

	private TeamMongoRepository teamRepository;
	private MatchMongoRepository matchRepository;
	private MatchManagerSwingView managerSwingView;
	private TeamController teamController;
	private MatchController matchController;
	private FrameFixture window;

	private static final String MATCH_MANAGER_DB_NAME = "match-manager";
	private static final String TEAM_COLLECTION_NAME = "team";
	private static final String MATCH_COLLECTION_NAME = "match";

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

	@Override
	protected void onSetUp() throws Exception {
		mongoClient = new MongoClient(new ServerAddress(serverAddress));
		mongoClient.getDatabase(MATCH_MANAGER_DB_NAME).drop();
		teamRepository = new TeamMongoRepository(mongoClient, MATCH_MANAGER_DB_NAME, TEAM_COLLECTION_NAME);
		matchRepository = new MatchMongoRepository(mongoClient, MATCH_MANAGER_DB_NAME, MATCH_COLLECTION_NAME);
		GuiActionRunner.execute(() -> {
			managerSwingView = new MatchManagerSwingView();
			teamController = new TeamController(managerSwingView, teamRepository);
			matchController = new MatchController(managerSwingView, teamRepository, matchRepository);
			managerSwingView.setTeamController(teamController);
			managerSwingView.setMatchController(matchController);
			return managerSwingView;
		});
		window = new FrameFixture(robot(), managerSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test @GUITest
	public void testShowAllTeams() {
		Team team1 = new Team("1", "a team");
		Team team2 = new Team("2", "another team");
		teamRepository.save(team1);
		teamRepository.save(team2);
		GuiActionRunner.execute(() -> teamController.allTeams());
		assertThat(window.comboBox("homeTeamComboBox").contents())
			.containsExactly(team1.toString(), team2.toString());
		assertThat(window.comboBox("awayTeamComboBox").contents())
			.containsExactly(team1.toString(), team2.toString());
	}

	@Test @GUITest
	public void testTeamAddButtonSuccess() {
		window.textBox("teamIdTextBox").enterText("1");
		window.textBox("teamNameTextBox").enterText("team");
		window.button(JButtonMatcher.withText("Add team")).click();
		assertThat(window.comboBox("homeTeamComboBox").contents())
			.containsExactly(new Team("1", "team").toString());
		assertThat(window.comboBox("awayTeamComboBox").contents())
			.containsExactly(new Team("1", "team").toString());
	}

	@Test @GUITest
	public void testTeamAddButtonError() {
		teamRepository.save(new Team("1", "existing team"));
		window.textBox("teamIdTextBox").enterText("1");
		window.textBox("teamNameTextBox").enterText("existing team");
		window.button(JButtonMatcher.withText("Add team")).click();
		assertThat(window.comboBox("homeTeamComboBox").contents())
			.isEmpty();
		assertThat(window.comboBox("awayTeamComboBox").contents())
			.isEmpty();
		window.label("errorMessageLabel")
			.requireText("Already existing team with id 1: "
				+ new Team("1", "existing team"));
	}

	@Test @GUITest
	public void testShowAllMatches() {
		Match match1 = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		Match match2 = new Match("2", HOME_TEAM_ID, AWAY_TEAM_ID, 2, 1);
		matchRepository.save(match1);
		matchRepository.save(match2);
		GuiActionRunner.execute(() -> matchController.allMatches());
		assertThat(window.list("matchList").contents())
			.containsExactly(match1.toString(), match2.toString());
	}

	@Test @GUITest
	public void testMatchAddButtonSuccess() {
		teamRepository.save(new Team(HOME_TEAM_ID, "a team"));
		teamRepository.save(new Team(AWAY_TEAM_ID, "another team"));
		GuiActionRunner.execute(() -> teamController.allTeams());
		window.comboBox("homeTeamComboBox").selectItem(0);
		window.comboBox("awayTeamComboBox").selectItem(1);
		window.textBox("homeScoreTextBox").enterText("1");
		window.textBox("awayScoreTextBox").enterText("2");
		window.textBox("matchIdTextBox").enterText("1");
		window.button(JButtonMatcher.withText("Add match")).click();
		assertThat(window.list("matchList").contents())
			.containsExactly(
				new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2)
				.toString());
	}

	@Test @GUITest
	public void testMatchAddButtonError() {
		teamRepository.save(new Team(HOME_TEAM_ID, "a team"));
		teamRepository.save(new Team(AWAY_TEAM_ID, "another team"));
		GuiActionRunner.execute(() -> teamController.allTeams());
		matchRepository.save(new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2));
		window.comboBox("homeTeamComboBox").selectItem(0);
		window.comboBox("awayTeamComboBox").selectItem(1);
		window.textBox("homeScoreTextBox").enterText("1");
		window.textBox("awayScoreTextBox").enterText("2");
		window.textBox("matchIdTextBox").enterText("1");
		window.button(JButtonMatcher.withText("Add match")).click();
		window.label("errorMessageLabel")
			.requireText("Already existing match with id 1: "
				+ new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2));
		assertThat(window.list("matchList").contents())
			.isEmpty();
	}

	@Test @GUITest
	public void testDeleteButtonSuccess() {
		matchRepository.save(new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2));
		GuiActionRunner.execute(() -> matchController.allMatches());
		window.list("matchList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete selected")).click();
		assertThat(window.list("matchList").contents())
			.isEmpty();
	}

	@Test @GUITest
	public void testDeleteButtonError() {
		Match match = new Match("1", HOME_TEAM_ID, AWAY_TEAM_ID, 1, 2);
		GuiActionRunner.execute(
			() -> managerSwingView.getListMatchesModel().addElement(match));
		window.list("matchList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete selected")).click();
		assertThat(window.list("matchList").contents())
			.containsExactly(match.toString());
		window.label("errorMessageLabel")
			.requireText("No existing match with id 1: " + match);
	}

}
