package rules;
// Muhammad Hassan Irfan
// Qalam ID: 464849
import static org.junit.Assert.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * Testing strategy (brief):
     * - For guessFollowsGraphss
     *   * empty input
     *   * 	tweets without mentions
     *   * single mention
     *   * multiple mentions in one tweet
     *   multiple tweets from same author (should union mentions, unique)
     *   * Self-mention should not create self-follow
     *
     * - For influencersss
     *   * empty graph -> empty list
     *   *	single user without followers -> empty list
     *   * single influencer
     *   *	multiple influencers with different counts -> ordered by count
     *   * tied influencer counts -> tie-breaker deterministic
     *
     * here usernames are handled case-insensitivelyi lowered case all.
     */

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // require -ea
    }

    /* here i ensures that an empty list results in an empty graphss */
    @Test
    public void testEmtpyTweetListEmpty() {
        List<Tweet> tweets = new ArrayList<>();
        assertTrue(SocialNetwork.guessFollowsGraph(tweets).isEmpty());
    }

    /* here i verifies that tweets with no mentions do not add entriesss */
    @Test
    public void testTweetsNoMentions() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(1, "hassanirfan", "Just a plain tweet", Instant.ofEpochSecond(1000)));
        // no mentions -> empty graph
        assertTrue(SocialNetwork.guessFollowsGraph(tweets).isEmpty());
    }

    /* here i tested whether a user who mentions someoness is correctly addedd */
    @Test
    public void testTweetsSingleMention() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(1, "ayesha", "hello @bilal how are you", Instant.now()));
        Map<String, java.util.Set<String>> g = SocialNetwork.guessFollowsGraph(tweets);

        assertEquals(1, g.size());
        assertTrue(g.containsKey("ayesha")); // here as u can see i lowercased it
        assertTrue(g.get("ayesha").contains("bilal"));
    }

    /* here i checkedif multiple mentioned users are linked to the tweet author */
    @Test
    public void testTweetsMultipleMentions() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(2, "ayesha", "@bilal @chand check this out", Instant.now()));
        Map<String, java.util.Set<String>> g = SocialNetwork.guessFollowsGraph(tweets);

        assertEquals(1, g.size());
        assertTrue(g.get("ayesha").contains("bilal"));
        assertTrue(g.get("ayesha").contains("chand"));
        assertEquals(2, g.get("ayesha").size());
    }

    /*here i ensuresd that repeated mentions from the same user are captured toooo */
    @Test
    public void testTweetsMultipleTweetsFromSameUser() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(3, "ayesha", "@bilal hello", Instant.now()));
        tweets.add(new Tweet(4, "ayesha", "bye @bilal and hi @chand", Instant.now()));
        Map<String, java.util.Set<String>> g = SocialNetwork.guessFollowsGraph(tweets);

        assertEquals(1, g.size());
        assertTrue(g.get("ayesha").contains("bilal"));
        assertTrue(g.get("ayesha").contains("chand"));
        // bilal mentioned twice but appears once hence i made it unique
        assertEquals(2, g.get("ayesha").size());
    }

    /* here i wanted to point out that self mention should not create self follow */
    @Test
    public void testTweetsWithSelfMentionIgnored() {
        List<Tweet> tweets = new ArrayList<>();
        tweets.add(new Tweet(5, "hassanirfan", "I mention myself @hassanirfan", Instant.now()));
        Map<String, java.util.Set<String>> g = SocialNetwork.guessFollowsGraph(tweets);

        // as u can check no edges because self mention is ignored
        assertTrue(g.isEmpty());
    }

    /* here i verified that no users yield an emptyss influencer listss */
    @Test
    public void testInfluencersWwithEmptyGraph() {
        Map<String, java.util.Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue(influencers.isEmpty());
    }

    /* here i tested that that a user without followers yields no influencers. */
    @Test
    public void testInfluencersWithSingleUserNoFollowers() {
        Map<String, java.util.Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("ayesha", new HashSet<>()); // ayesha follows nobody
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        // no one has followers -> empty
        assertTrue(influencers.isEmpty());
    }

    /* here i verified correct identification of the only influencer. */
    @Test
    public void testInfluencersWithSingleInfluencer() {
        Map<String, java.util.Set<String>> followsGraph = new HashMap<>();
        // two people follow bilal
        java.util.Set<String> a = new HashSet<>();
        a.add("bilal");
        java.util.Set<String> c = new HashSet<>();
        c.add("bilal");

        followsGraph.put("ayesha", a);
        followsGraph.put("chand", c);

        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertEquals(1, influencers.size());
        assertEquals("bilal", influencers.get(0));
    }

    /* here i tested  for correct influencer orderingsss */
    @Test
    public void testInfluencersWithMultipleOrdering() {
        Map<String, java.util.Set<String>> followsGraph = new HashMap<>();

        java.util.Set<String> a = new HashSet<>();
        a.add("bilal");
        a.add("chand"); // ayesha follows bilal and      chand

        java.util.Set<String> b = new HashSet<>();
        b.add("bilal"); // danish follows bilal

        java.util.Set<String> c = new HashSet<>();
        c.add("usman"); // hassanirfan follows usman (Pakistani name used)

        followsGraph.put("ayesha", a);
        followsGraph.put("danish", b);
        followsGraph.put("hassanirfan", c);

        List<String> influencers = SocialNetwork.influencers(followsGraph);
        // here follower counts  bilal has 2 followerss  chand has 1, usman has 1
        assertEquals(3, influencers.size());
        assertEquals("bilal", influencers.get(0));
        // chand and usman both have 1 follower this here is a  tie breaker so i used alphabatic order to order them
        assertEquals("chand", influencers.get(1));
        assertEquals("usman", influencers.get(2));
    }

    /* 1here i ensuredss equal influencers are handled correctly  */
    @Test
    public void testInfluencersWithTiedCounts() {
        Map<String, java.util.Set<String>> followsGraph = new HashMap<>();

        java.util.Set<String> a = new HashSet<>();
        a.add("bilal"); // ayesha follows bilal
        a.add("chand"); // ayesha follows chand

        java.util.Set<String> b = new HashSet<>();
        b.add("chand"); // danish follows chand
        b.add("bilal"); // danish follows bilal

        followsGraph.put("ayesha", a);
        followsGraph.put("danish", b);

        // nnnow bilal and chand each have 2 followers ayesha  and  danish
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertEquals(2, influencers.size());
        assertEquals("bilal", influencers.get(0));
        assertEquals("chand", influencers.get(1));
    }
}
