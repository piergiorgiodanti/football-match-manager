package com.danti.football.app.swing;

import java.awt.EventQueue;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.danti.football.view.swing.MatchManagerSwingView;

public class MatchManagerSwingApp {

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				MatchManagerSwingView frame = new MatchManagerSwingView();
				frame.setVisible(true);
			} catch (Exception e) {
				Logger.getLogger(MatchManagerSwingApp.class.getName())
					.log(Level.SEVERE, "Exception", e);
			}
		});
	}

}
