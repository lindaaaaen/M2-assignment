package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     *
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) {
        final String url = String.format("https://dog.ceo/api/breed/%s/list", breed.toLowerCase());

        Request req = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response resp = client.newCall(req).execute()) {
            if (!resp.isSuccessful() || resp.body() == null) {
                throw new BreedFetcher.BreedNotFoundException(
                        "HTTP error fetching sub-breeds: " + (resp != null ? resp.code() : -1));
            }

            JSONObject root = new JSONObject(resp.body().string());
            String status = root.optString("status", "");


            if ("error".equalsIgnoreCase(status)) {
                throw new BreedFetcher.BreedNotFoundException(root.optString("message", "Unknown API error"));
            }

            JSONArray arr = root.getJSONArray("message");
            List<String> result = new ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                result.add(arr.getString(i));
            }
            return result;
        } catch (Exception e) {

            throw new BreedFetcher.BreedNotFoundException(e.getMessage());
        }
    }
}
        // TODO Task 1: Complete this method based on its provided documentation
        //      and the documentation for the dog.ceo API. You may find it helpful
        //      to refer to the examples of using OkHttpClient from the last lab,
        //      as well as the code for parsing JSON responses.
        // return statement included so that the starter code can compile and run.
