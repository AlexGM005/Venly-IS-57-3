package com.venly.backend.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.venly.backend.model.Movie;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Implementación de MovieRepository sobre la colección "Peliculas" del archivo JSON local.
 * Usa JsonDataStore y Jackson para leer y escribir la colección dentro de data/Base.json.
 */

@Repository
public class JsonMovieRepository implements MovieRepository {

    private static final String COLLECTION_KEY = "Peliculas";
    private static final TypeReference<List<Movie>> MOVIE_LIST_TYPE = new TypeReference<>() {
    };

    private final JsonDataStore dataStore;

    // Inyecta el almacén JSON compartido por todos los repositorios.
    public JsonMovieRepository(JsonDataStore dataStore) {
        this.dataStore = dataStore;
    }

    // Inserta la película en el JSON con el siguiente id incremental disponible.
    @Override
    public Movie save(Movie movie) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Inserción de nueva película\nDe: JsonMovieRepository.java -> Hacia: data/Base.json");
        return dataStore.insert(COLLECTION_KEY, MOVIE_LIST_TYPE, movie, Movie::getId, Movie::setId);
    }

    // Sustituye en el JSON la película con el mismo id; falla si no existe.
    @Override
    public Movie update(Movie movie) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Actualización de película existente\nDe: JsonMovieRepository.java -> Hacia: data/Base.json");
        return dataStore.replace(COLLECTION_KEY, MOVIE_LIST_TYPE, movie, Movie::getId);
    }

    // Lee la colección del JSON y filtra por id; vacío si el id es nulo o no existe.
    @Override
    public Optional<Movie> findById(Long id) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Consulta de película por id\nDe: JsonMovieRepository.java -> Hacia: data/Base.json");
        if (id == null) {
            return Optional.empty();
        }
        return findAll().stream().filter(m -> Objects.equals(m.getId(), id)).findFirst();
    }

    // Carga desde el JSON la colección completa de películas.
    @Override
    public List<Movie> findAll() {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Listado completo de películas\nDe: JsonMovieRepository.java -> Hacia: data/Base.json");
        return dataStore.getCollection(COLLECTION_KEY, MOVIE_LIST_TYPE);
    }

    /**
     * Viene desde MovieServiceImpl.java: adquiere el lock de JsonDataStore y elimina
     * de forma atómica la película cuyo id coincida en la colección "Peliculas" de data/Base.json.
     */
    @Override
    public boolean deleteById(Long id) {
        System.out.println("\n[VENLY TRACE - BACKEND] 🔵 Acción: Eliminación de película por id\nDe: JsonMovieRepository.java -> Hacia: data/Base.json");
        if (id == null) {
            return false;
        }
        return dataStore.updateCollection(COLLECTION_KEY, MOVIE_LIST_TYPE,
                movies -> movies.removeIf(m -> Objects.equals(m.getId(), id)));
    }
}
