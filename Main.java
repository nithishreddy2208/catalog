import java.io.*;
import java.math.BigInteger;
import java.util.*;
import org.json.JSONObject;

public class Main {
    public static void main(String[] args) throws Exception {
        String inputFile = "input1.json";
        StringBuilder contentBuilder = new StringBuilder();
        BufferedReader reader = new BufferedReader(new FileReader(inputFile));
        String currentLine;
        while ((currentLine = reader.readLine()) != null) {
            contentBuilder.append(currentLine);
        }
        reader.close();

        JSONObject inputJson = new JSONObject(contentBuilder.toString());
        JSONObject metadata = inputJson.getJSONObject("keys");
        int requiredPoints = metadata.getInt("k");

        List<BigInteger> xCoordinates = new ArrayList<>();
        List<BigInteger> yCoordinates = new ArrayList<>();

        for (String entry : inputJson.keySet()) {
            if (entry.equals("keys")) continue;

            int xVal = Integer.parseInt(entry);
            JSONObject yObject = inputJson.getJSONObject(entry);
            int baseValue = Integer.parseInt(yObject.getString("base"));
            String encoded = yObject.getString("value");

            BigInteger yVal = new BigInteger(encoded, baseValue);
            xCoordinates.add(BigInteger.valueOf(xVal));
            yCoordinates.add(yVal);

            if (xCoordinates.size() == requiredPoints) break;
        }

        BigInteger reconstructedSecret = interpolateAtZero(xCoordinates, yCoordinates);
        System.out.println("Recovered Secret: " + reconstructedSecret);
    }

    // Performs Lagrange interpolation to find the secret at x = 0
    private static BigInteger interpolateAtZero(List<BigInteger> xVals, List<BigInteger> yVals) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < xVals.size(); i++) {
            BigInteger xi = xVals.get(i);
            BigInteger yi = yVals.get(i);

            BigInteger numeratorProduct = BigInteger.ONE;
            BigInteger denominatorProduct = BigInteger.ONE;

            for (int j = 0; j < xVals.size(); j++) {
                if (i == j) continue;
                BigInteger xj = xVals.get(j);

                numeratorProduct = numeratorProduct.multiply(xj.negate());
                denominatorProduct = denominatorProduct.multiply(xi.subtract(xj));
            }

            BigInteger term = yi.multiply(numeratorProduct).divide(denominatorProduct);
            result = result.add(term);
        }

        return result;
    }
}
