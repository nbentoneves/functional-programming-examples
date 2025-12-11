package demo.fp;


import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ProcessPerson {

    private final boolean enabled;

    public String process() {
        return "Processing Person";
    }

}
