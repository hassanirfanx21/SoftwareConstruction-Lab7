package rules;
//Muhammad Hassan Irfan
//Qalam ID: 464849
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Comparator;

/**
 * SocialNetwork provides methods that operate on a social network.
 *
 * A social network is represented by a Map<String, Set<String>> where map[A] is
 * the set of people that person A follows on Twitter, and all people are
 * represented by their Twitter usernames. Users can't follow themselves. If A
 * doesn't follow anybody, then map[A] may be the empty set, or A may not even exist
 * as a key in the map; this is true even if A is followed by other people in the network.
 * Twitter usernames are not case sensitive, so "ernie" is the same as "ERNie".
 * A username should appear at most once as a key in the map or in any given
 * map[A] set.
 *
 * DO NOT change the method signatures and specifications of these methods, but
 * you should implement their method bodies, and you may add new public or
 * private methods or classes if you like.
 */

public class SocialNetwork {

    // here i used regex to extract @mentions from tweets
    private static final Pattern MENTION_PATTERN = Pattern.compile("@([A-Za-z0-9_-]+)");

    /**
     * Guess who might follow whom, from evidence found in tweets.
     *
     * @param tweets
     *            a list of tweets providing the evidence, not modified by this
     *            method.
     * @return a social network (as defined above) in which Ernie follows Bert
     *         if and only if there is evidence for it in the given list of
     *         tweets.
     *         One kind of evidence that Ernie follows Bert is if Ernie
     *         @-mentions Bert in a tweet. This must be implemented. Other kinds
     *         of evidence may be used at the implementor's discretion.
     *         All the Twitter usernames in the returned social network must be
     *         either authors or @-mentions in the list of tweets.
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
        Map<String, Set<String>> follows = new HashMap<>();

        if (tweets == null) {
            return follows;
        }
//here i am getting tweets
        for (Tweet t : tweets) {
            if (t == null) continue;

            String author = t.getAuthor();
            if (author == null || author.trim().isEmpty()) continue;
            String authorNorm = author.toLowerCase();

            String text = t.getText();
            if (text == null) continue;

            Matcher m = MENTION_PATTERN.matcher(text);
            while (m.find()) {
                String mentioned = m.group(1);
                if (mentioned == null || mentioned.trim().isEmpty()) continue;
                String mentionedNorm = mentioned.toLowerCase();

                // Skip self-mentions
                if (mentionedNorm.equals(authorNorm)) continue;

                follows.computeIfAbsent(authorNorm, k -> new HashSet<>()).add(mentionedNorm);
            }
        }

        return follows;
    }

    /**
     * Find the people in a social network who have the greatest influence, in
     * the sense that they have the most followers.
     *
     * @param followsGraph
     *            a social network (as defined above)
     * @return a list of all distinct Twitter usernames in followsGraph, in
     *         descending order of follower count.
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
        if (followsGraph == null || followsGraph.isEmpty()) {
            return new ArrayList<>(); 
        }

        // her i counted followers for each user
        Map<String, Integer> followerCount = new HashMap<>();

        // here i ensuredd that     names that appear as keys or values
        for (Map.Entry<String, Set<String>> entry : followsGraph.entrySet()) {
            String follower = entry.getKey();
            followerCount.putIfAbsent(follower, 0);
            Set<String> following = entry.getValue();
            if (following == null) continue;
            for (String followed : following) {
                if (followed == null) continue;
                followerCount.put(followed, followerCount.getOrDefault(followed, 0) + 1);
            }
        }

        // here i build list of users with at least one followerssss
        List<String> usersWithFollowers = new ArrayList<>();
        for (Map.Entry<String, Integer> e : followerCount.entrySet()) {
            if (e.getValue() > 0) {
                usersWithFollowers.add(e.getKey());
            }
        }

        // here i sorted by follower countsss
        Collections.sort(usersWithFollowers, new Comparator<String>() {
            @Override
            public int compare(String u1, String u2) {
                int c1 = followerCount.getOrDefault(u1, 0);
                int c2 = followerCount.getOrDefault(u2, 0);
                if (c1 != c2) {
                    return Integer.compare(c2, c1); 
                } else {
                    return u1.compareTo(u2); 
                }
            }
        });

        return usersWithFollowers;
    }
}
