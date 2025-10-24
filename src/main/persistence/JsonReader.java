package persistence;


import java.io.IOException;

import model.LearnState;

// Represents a reader that reads workroom from JSON data stored in file
public class JsonReader {
    private final String source;

    // EFFECTS: constructs a reader for the given file source
    public JsonReader(String source) {
        this.source = source;
    }
    
    // EFFECTS: reads workroom from file and returns it;
    // throws IOException if an error occurs reading data from file
    public LearnState read() throws IOException {

        return null;
    }

    //EFFECTS:  returns the source path for this reader
    public String getSource() {
        return source;
    }

}
