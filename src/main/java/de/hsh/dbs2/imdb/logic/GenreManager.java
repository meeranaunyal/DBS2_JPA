package de.hsh.dbs2.imdb.logic;
import de.hsh.inform.dbs2.entities.Genre;
import de.hsh.inform.dbs2.util.EMFSingleton;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;


public class GenreManager {

	public List<String> getGenres() {
		
		try (EntityManager em = EMFSingleton
			.getEntityManagerFactory().createEntityManager()){

				List<Genre> genres = em.createQuery(
					"SELECT g FROM Genre g ORDER BY g.genre",
					Genre.class
				).getResultList();

				List<String> result = new ArrayList<>();

				for (Genre genre : genres) {
					result.add(genre.getGenre());
				}

				return result;
		}
	}


}
