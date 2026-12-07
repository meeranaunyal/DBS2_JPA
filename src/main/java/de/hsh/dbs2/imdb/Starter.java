package de.hsh.dbs2.imdb;

import javax.swing.SwingUtilities;

import de.hsh.dbs2.imdb.gui.SearchMovieDialog;
import de.hsh.dbs2.imdb.gui.SearchMovieDialogCallback;
import de.hsh.dbs2.imdb.util.Configuration;
import de.hsh.inform.dbs2.util.EMFSingleton;

public class Starter {

	/**
	 * @param args command line arguments (none)
	 */
	public static void main(String[] args) {
		Configuration.read();
		System.setProperty("sun.java2d.uiScale", ""+Configuration.getGuiScale());
		// configureHiDpiScaling();
		SwingUtilities.invokeLater(() -> new Starter().run());
	}
	
	public void run() {
        try {
            EMFSingleton.getEntityManagerFactory();
        } catch (Exception e) {
            e.printStackTrace();
			System.exit(1);
        }
        SearchMovieDialogCallback callback = new SearchMovieDialogCallback();
		SearchMovieDialog sd = new SearchMovieDialog(callback);
		sd.setVisible(true);
	}
}
