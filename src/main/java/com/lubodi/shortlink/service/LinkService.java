package com.lubodi.shortlink.service;

import com.lubodi.shortlink.exception.NotFoundException;
import com.lubodi.shortlink.model.Link;
import com.lubodi.shortlink.repository.LinkRepository;
import com.lubodi.shortlink.util.Base62;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LinkService {

    private final LinkRepository repository;

    public LinkService(LinkRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates a short link for the given URL, or returns the existing one if the
     * same URL was already shortened (idempotency).
     */
    @Transactional
    public Link createOrGet(String originalUrl) {
        return repository.findByOriginalUrl(originalUrl)
                .orElseGet(() -> shorten(originalUrl));
    }

    private Link shorten(String originalUrl) {
        // Persist first so the DB assigns the auto-increment id, then derive a
        // collision-free Base62 code from that id.
        Link link = repository.save(new Link(originalUrl));
        link.setCode(Base62.encode(link.getId()));
        return repository.save(link);
    }

    /**
     * Resolves a code to its link and increments the hit counter (used by redirect).
     */
    @Transactional
    public Link resolveAndCountHit(String code) {
        Link link = findByCode(code);
        link.incrementHits();
        return link;
    }

    /**
     * Returns link stats without counting a hit.
     */
    @Transactional(readOnly = true)
    public Link getStats(String code) {
        return findByCode(code);
    }

    private Link findByCode(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("No link found for code: " + code));
    }
}
