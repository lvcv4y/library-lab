package fr.centralesupelec.biblio.controllers.edition_tiles;

import fr.centralesupelec.biblio.sql_dataclasses.Edition;

/*
 * This class is quite empty, and maybe the abstract class EditionTileController is useless yet.
 * But making BorrowTileController extends BookTileController doesn't really make sense IMO.
 */
public class BookTileController extends EditionTileController {
    public BookTileController(Edition edition) {
        super(edition);
    }
}
