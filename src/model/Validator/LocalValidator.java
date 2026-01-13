package model.Validator;

public class LocalValidator implements IWordValidator {
    @Override
    public boolean validate(String word) {
        // Simple validation: check length (maybe check existence in local dictionary
        // later)
        return word != null && word.length() == 5;
    }
}
