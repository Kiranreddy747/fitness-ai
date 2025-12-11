
package com.fitness.ai.service;

import org.dmg.pmml.FieldName;
import org.jpmml.evaluator.*;
import org.jpmml.evaluator.FieldValue; 
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.*;

@Service
public class MlService {

    private Evaluator evaluator;

    @PostConstruct  // runs once after startup
    public void init() throws Exception {
        InputStream is = getClass().getResourceAsStream("/model/model.pmml");
        evaluator = new LoadingModelEvaluatorBuilder().load(is).build();
        evaluator.verify(); // sanity check
    }

    public String predictWorkout(Integer age, Double weight, String goal) {
        // 1.  Prepare exactly the same fields the model expects
        Map<String, Object> fields = new HashMap<>();
        fields.put("age", age);
        fields.put("weight", weight);
        fields.put("goal", goal);

        // 2.  Convert to PMML arguments
        Map<FieldName, FieldValue> args = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : fields.entrySet()) {
            FieldName fn = FieldName.create(e.getKey());
            Object raw = e.getValue();
            InputField inputField = evaluator.getInputFields().stream()
                .filter(f -> f.getName().equals(fn))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown field: " + fn));
            FieldValue fv = inputField.prepare(raw);
            args.put(fn, fv);
        }

        // 3.  Evaluate
        Map<FieldName, ?> results = evaluator.evaluate(args);
        FieldName target = evaluator.getTargetFields().get(0).getName();
        Object result = results.get(target);

        return result.toString(); // "Burpees", "Squats", etc.
    }
}