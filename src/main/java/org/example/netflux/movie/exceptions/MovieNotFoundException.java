package org.example.netflux.movie.exceptions;

import java.util.Collection;

public class MovieNotFoundException extends RuntimeException {

    public MovieNotFoundException(Collection<Long> ids) {
        super("Movie not found: " + ids);
    }
}
