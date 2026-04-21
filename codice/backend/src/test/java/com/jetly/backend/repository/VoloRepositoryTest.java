package com.jetly.backend.repository;

import com.jetly.backend.model.Jet;
import com.jetly.backend.model.Volo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class VoloRepositoryTest {

    @Autowired
    private VoloRepository voloRepository;

    @Autowired
    private JetRepository jetRepository;

    @Test
    void testFindByJetAndDataBetween() {
        Jet jet = new Jet();
        jet.setId("TEST-JET");
        jetRepository.save(jet);

        LocalDateTime now = LocalDateTime.now();
        
        Volo v1 = new Volo();
        v1.setId("V1");
        v1.setJet(jet);
        v1.setData(now);
        voloRepository.save(v1);

        // Cerchiamo nell'intervallo +- 1 ora
        List<Volo> found = voloRepository.findByJetAndDataBetween(jet, now.minusHours(1), now.plusHours(1));
        
        assertEquals(1, found.size());
        assertEquals("V1", found.get(0).getId());
    }
}
