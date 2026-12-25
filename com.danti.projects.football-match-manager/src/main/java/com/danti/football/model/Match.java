package com.danti.football.model;

import java.util.Objects;

public class Match {
	 
	private String id;
	private String homeTeamId;
	private String awayTeamId;
	private int homeScore;
	private int awayScore;

	public Match(String id, String homeTeamId, String awayTeamId, int homeScore, int awayScore) {
		this.id = id;
		this.homeTeamId = homeTeamId;
		this.awayTeamId = awayTeamId;
		this.homeScore = homeScore;
		this.awayScore = awayScore;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getHomeTeamId() {
		return homeTeamId;
	}

	public void setHomeTeamId(String homeTeamId) {
		this.homeTeamId = homeTeamId;
	}

	public String getAwayTeamId() {
		return awayTeamId;
	}

	public void setAwayTeamId(String awayTeamId) {
		this.awayTeamId = awayTeamId;
	}

	public int getHomeScore() {
		return homeScore;
	}

	public void setHomeScore(int homeScore) {
		this.homeScore = homeScore;
	}

	public int getAwayScore() {
		return awayScore;
	}

	public void setAwayScore(int awayScore) {
		this.awayScore = awayScore;
	}

	@Override
	public int hashCode() {
		return Objects.hash(Integer.valueOf(awayScore), awayTeamId, Integer.valueOf(homeScore), homeTeamId, id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Match other = (Match) obj;
		return awayScore == other.awayScore && Objects.equals(awayTeamId, other.awayTeamId)
				&& homeScore == other.homeScore && Objects.equals(homeTeamId, other.homeTeamId)
				&& Objects.equals(id, other.id);
	}

	@Override
	public String toString() {
		return "Match [id=" + id + ", homeTeamId=" + homeTeamId + ", awayTeamId=" + awayTeamId + ", homeScore="
				+ homeScore + ", awayScore=" + awayScore + "]";
	}

}
