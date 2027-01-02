package com.danti.football.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.launcher.ApplicationLauncher.application;

import java.util.regex.Pattern;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.bson.Document;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoClient;
import com.mongodb.client.model.Filters;

@RunWith(GUITestRunner.class)
public class MatchManagerSwingAppE2E extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:5");

	private static final String MATCH_MANAGER_DB_NAME = "match-manager";
	private static final String TEAM_COLLECTION_NAME = "team";
	private static final String MATCH_COLLECTION_NAME = "match";

	private static final String TEAM_FIXTURE_1_ID = "T1";
	private static final String TEAM_FIXTURE_2_ID = "T2";
	private static final String TEAM_FIXTURE_1_NAME = "a team";
	private static final String TEAM_FIXTURE_2_NAME = "another team";
	private static final String MATCH_FIXTURE_ID = "M1";
	private static final int MATCH_FIXTURE_HOME_SCORE = 1;
	private static final int MATCH_FIXTURE_AWAY_SCORE = 2;

	private MongoClient mongoClient;

	private FrameFixture window;

	@Override
	protected void onSetUp() throws Exception {
		String containerIpAddress = mongo.getHost();
		Integer mappedPort = mongo.getFirstMappedPort();
		mongoClient = new MongoClient(containerIpAddress, mappedPort);
		mongoClient.getDatabase(MATCH_MANAGER_DB_NAME).drop();
		addTestTeamToDatabase(TEAM_FIXTURE_1_ID, TEAM_FIXTURE_1_NAME);
		addTestTeamToDatabase(TEAM_FIXTURE_2_ID, TEAM_FIXTURE_2_NAME);
		addTestMatchToDatabase(MATCH_FIXTURE_ID, TEAM_FIXTURE_1_ID, TEAM_FIXTURE_2_ID,
				MATCH_FIXTURE_HOME_SCORE, MATCH_FIXTURE_AWAY_SCORE);
		application("com.danti.football.app.swing.MatchManagerSwingApp")
			.withArgs(
				"--mongo-host=" + containerIpAddress,
				"--mongo-port=" + mappedPort.toString(),
				"--db-name=" + MATCH_MANAGER_DB_NAME,
				"--db-team-collection=" + TEAM_COLLECTION_NAME,
				"--db-match-collection=" + MATCH_COLLECTION_NAME
			)
			.start();
		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
			@Override
			protected boolean isMatching(JFrame frame) {
				return "Football Match Manager View".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test @GUITest
	public void testOnStartAllDatabaseElementsAreShown() {
		assertThat(window.comboBox("homeTeamComboBox").contents())
			.anySatisfy(e -> assertThat(e).contains(
				TEAM_FIXTURE_1_ID, TEAM_FIXTURE_1_NAME))
			.anySatisfy(e -> assertThat(e).contains(
				TEAM_FIXTURE_2_ID, TEAM_FIXTURE_2_NAME));
		assertThat(window.comboBox("awayTeamComboBox").contents())
			.anySatisfy(e -> assertThat(e).contains(
				TEAM_FIXTURE_1_ID, TEAM_FIXTURE_1_NAME))
			.anySatisfy(e -> assertThat(e).contains(
				TEAM_FIXTURE_2_ID, TEAM_FIXTURE_2_NAME));
		assertThat(window.list("matchList").contents())
			.anySatisfy(e -> assertThat(e).contains(
				MATCH_FIXTURE_ID,
				TEAM_FIXTURE_1_ID,
				TEAM_FIXTURE_2_ID,
				String.valueOf(MATCH_FIXTURE_HOME_SCORE),
				String.valueOf(MATCH_FIXTURE_AWAY_SCORE)));
	}

	@Test @GUITest
	public void testTeamAddButtonSuccess() {
		window.textBox("teamIdTextBox").enterText("T10");
		window.textBox("teamNameTextBox").enterText("new team");
		window.button(JButtonMatcher.withText("Add team")).click();
		assertThat(window.comboBox("homeTeamComboBox").contents())
			.anySatisfy(e -> assertThat(e).contains("T10", "new team"));
		assertThat(window.comboBox("awayTeamComboBox").contents())
			.anySatisfy(e -> assertThat(e).contains("T10", "new team"));
	}

	@Test @GUITest
	public void testTeamAddButtonError() {
		window.textBox("teamIdTextBox").enterText(TEAM_FIXTURE_1_ID);
		window.textBox("teamNameTextBox").enterText("new team");
		window.button(JButtonMatcher.withText("Add team")).click();
		assertThat(window.label("errorMessageLabel").text())
			.contains(TEAM_FIXTURE_1_ID, TEAM_FIXTURE_1_NAME);
	}

	@Test @GUITest
	public void testMatchAddButtonSuccess() {
		window.comboBox("homeTeamComboBox").selectItem(0);
		window.comboBox("awayTeamComboBox").selectItem(1);
		window.textBox("homeScoreTextBox").enterText("3");
		window.textBox("awayScoreTextBox").enterText("4");
		window.textBox("matchIdTextBox").enterText("M10");
		window.button(JButtonMatcher.withText("Add match")).click();
		assertThat(window.list("matchList").contents())
			.anySatisfy(e -> assertThat(e).contains("M10",
				TEAM_FIXTURE_1_ID, TEAM_FIXTURE_2_ID, "3", "4"));
	}

	@Test @GUITest
	public void testMatchAddButtonError() {
		window.comboBox("homeTeamComboBox").selectItem(0);
		window.comboBox("awayTeamComboBox").selectItem(1);
		window.textBox("homeScoreTextBox").enterText("3");
		window.textBox("awayScoreTextBox").enterText("4");
		window.textBox("matchIdTextBox").enterText(MATCH_FIXTURE_ID);
		window.button(JButtonMatcher.withText("Add match")).click();
		assertThat(window.label("errorMessageLabel").text())
			.contains(
				MATCH_FIXTURE_ID,
				TEAM_FIXTURE_1_ID,
				TEAM_FIXTURE_2_ID,
				String.valueOf(MATCH_FIXTURE_HOME_SCORE),
				String.valueOf(MATCH_FIXTURE_AWAY_SCORE));
	}

	@Test @GUITest
	public void testMatchDeleteButtonSuccess() {
		window.list("matchList")
			.selectItem(Pattern.compile(".*" + MATCH_FIXTURE_ID + ".*"));
		window.button(JButtonMatcher.withText("Delete selected")).click();
		assertThat(window.list("matchList").contents())
			.noneMatch(e -> e.contains(MATCH_FIXTURE_ID));
	}

	@Test @GUITest
	public void testMatchDeleteButtonError() {
		window.list("matchList")
			.selectItem(Pattern.compile(".*" + MATCH_FIXTURE_ID + ".*"));
		removeTestMatchFromDatabase(MATCH_FIXTURE_ID);
		window.button(JButtonMatcher.withText("Delete selected")).click();
		assertThat(window.label("errorMessageLabel").text())
			.contains(
				MATCH_FIXTURE_ID,
				TEAM_FIXTURE_1_ID,
				TEAM_FIXTURE_2_ID,
				String.valueOf(MATCH_FIXTURE_HOME_SCORE),
				String.valueOf(MATCH_FIXTURE_AWAY_SCORE));
	}
	
	private void addTestTeamToDatabase(String id, String name) {
		mongoClient
			.getDatabase(MATCH_MANAGER_DB_NAME)
			.getCollection(TEAM_COLLECTION_NAME)
			.insertOne(
				new Document()
				.append("id", id)
				.append("name", name));
	}
	
	private void addTestMatchToDatabase(String id, String homeTeamId, String awayTeamId, 
			int homeScore, int awayScore) {
		mongoClient
			.getDatabase(MATCH_MANAGER_DB_NAME)
			.getCollection(MATCH_COLLECTION_NAME)
			.insertOne(
				new Document()
				.append("id", id)
				.append("homeTeam", homeTeamId)
				.append("awayTeam", awayTeamId)
				.append("homeScore", homeScore)
				.append("awayScore", awayScore));
	}

	private void removeTestMatchFromDatabase(String id) {
		mongoClient
			.getDatabase(MATCH_MANAGER_DB_NAME)
			.getCollection(MATCH_COLLECTION_NAME)
			.deleteOne(Filters.eq("id", id));
	}

}
