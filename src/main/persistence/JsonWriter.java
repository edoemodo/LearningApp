package persistence;

import model.LearnState;
import org.json.JSONObject;

import java.io.FileNotFoundException;
import java.io.PrintWriter;


// Represents a writer that writes JSON representation of workroom to file
public class JsonWriter {
    private PrintWriter writer;
    private String destination;
    
    // REQUIRES: destination is a valid relative path within ./data
    // MODIFIES: this
    // EFFECTS:  constructs a writer targeting the given destination
    public JsonWriter(String destination) {
        this.destination = destination;
    }

    // REQUIRES: destination can be created or truncated
    // MODIFIES: this
    // EFFECTS:  opens the underlying writer; throws if cannot open
     
    public void open() throws FileNotFoundException {
        writer = new PrintWriter(destination);
    }

    // REQUIRES: open() has been called; state != null; state.toJson() valid
    // MODIFIES: this, file at destination
    // EFFECTS:  writes JSON for state to the file (pretty-printed)
    public void write(LearnState ls) {
        JSONObject json = ls.toJson();
        saveToFile(json.toString()); // compact (one-line) JSON, just like the sample app
    }
    
    // MODIFIES: this
    // EFFECTS:  closes the writer
    public void close() {
        writer.close();
    }

    // EFFECTS: writes string to file
    private void saveToFile(String json) {
        writer.print(json);
    }


    // EFFECTS:  returns the destination path
    public String getDestination() {
        return destination;
    }

}
