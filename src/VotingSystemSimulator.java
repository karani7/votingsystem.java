import java.util.*;

// Voter class
class Voter {
    private String voterId;
    private String name;
    private boolean hasVoted;

    public Voter(String voterId, String name) {
        this.voterId = voterId;
        this.name = name;
        this.hasVoted = false;
    }

    public String getVoterId() { return voterId; }
    public String getName() { return name; }
    public boolean hasVoted() { return hasVoted; }
    public void markAsVoted() { this.hasVoted = true; }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Status: %s",
                voterId, name, hasVoted ? "Voted ✓" : "Not Voted");
    }
}

// Candidate class
class Candidate {
    private int candidateId;
    private String name;
    private String party;
    private int voteCount;

    public Candidate(int candidateId, String name, String party) {
        this.candidateId = candidateId;
        this.name = name;
        this.party = party;
        this.voteCount = 0;
    }

    public int getCandidateId() { return candidateId; }
    public String getName() { return name; }
    public String getParty() { return party; }
    public int getVoteCount() { return voteCount; }
    public void addVote() { this.voteCount++; }

    @Override
    public String toString() {
        return String.format("%d. %s (%s) - %d votes",
                candidateId, name, party, voteCount);
    }
}

// Main Voting System class
public class VotingSystemSimulator {
    private Map<String, Voter> voters;
    private List<Candidate> candidates;
    private Scanner scanner;

    public VotingSystemSimulator() {
        voters = new HashMap<>();
        candidates = new ArrayList<>();
        scanner = new Scanner(System.in);
        initializeCandidates();
    }

    // Initialize candidates
    private void initializeCandidates() {
        candidates.add(new Candidate(1, "Alice Johnson", "Progressive Party"));
        candidates.add(new Candidate(2, "Bob Martinez", "Unity Alliance"));
        candidates.add(new Candidate(3, "Carol Chen", "Reform Coalition"));
        candidates.add(new Candidate(4, "David Kumar", "Independent"));
    }

    // Register a new voter
    public void registerVoter() {
        System.out.println("\n=== VOTER REGISTRATION ===");

        System.out.print("Enter Voter ID: ");
        String voterId = scanner.nextLine().trim();

        if (voterId.isEmpty()) {
            System.out.println("❌ Error: Voter ID cannot be empty!");
            return;
        }

        if (voters.containsKey(voterId)) {
            System.out.println("❌ Error: Voter ID already exists!");
            return;
        }

        System.out.print("Enter Voter Name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("❌ Error: Name cannot be empty!");
            return;
        }

        Voter newVoter = new Voter(voterId, name);
        voters.put(voterId, newVoter);
        System.out.println("✓ Voter registered successfully: " + name);
    }

    // Cast a vote
    public void castVote() {
        System.out.println("\n=== CAST VOTE ===");

        if (voters.isEmpty()) {
            System.out.println("❌ No voters registered yet. Please register voters first.");
            return;
        }

        // Display eligible voters
        System.out.println("\nEligible Voters (who haven't voted yet):");
        boolean hasEligibleVoters = false;
        for (Voter voter : voters.values()) {
            if (!voter.hasVoted()) {
                System.out.println("  " + voter);
                hasEligibleVoters = true;
            }
        }

        if (!hasEligibleVoters) {
            System.out.println("❌ All registered voters have already voted!");
            return;
        }

        // Get voter ID
        System.out.print("\nEnter Voter ID: ");
        String voterId = scanner.nextLine().trim();

        Voter voter = voters.get(voterId);
        if (voter == null) {
            System.out.println("❌ Error: Voter ID not found!");
            return;
        }

        if (voter.hasVoted()) {
            System.out.println("❌ Error: This voter has already voted! Duplicate voting not allowed.");
            return;
        }

        // Display candidates
        System.out.println("\nCandidates:");
        for (Candidate candidate : candidates) {
            System.out.printf("  %d. %s (%s)\n",
                    candidate.getCandidateId(),
                    candidate.getName(),
                    candidate.getParty());
        }

        // Get vote
        System.out.print("\nEnter Candidate Number (1-" + candidates.size() + "): ");
        try {
            int candidateChoice = Integer.parseInt(scanner.nextLine().trim());

            if (candidateChoice < 1 || candidateChoice > candidates.size()) {
                System.out.println("❌ Error: Invalid candidate number!");
                return;
            }

            Candidate selectedCandidate = candidates.get(candidateChoice - 1);
            selectedCandidate.addVote();
            voter.markAsVoted();

            System.out.println("✓ Vote cast successfully for " + selectedCandidate.getName() + "!");

        } catch (NumberFormatException e) {
            System.out.println("❌ Error: Please enter a valid number!");
        }
    }

    // Display results
    public void displayResults() {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║              ELECTION RESULTS                         ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");

        int totalVotes = 0;
        for (Candidate candidate : candidates) {
            totalVotes += candidate.getVoteCount();
        }

        int registeredVoters = voters.size();
        int votedCount = 0;
        for (Voter voter : voters.values()) {
            if (voter.hasVoted()) votedCount++;
        }

        System.out.println("\n📊 Statistics:");
        System.out.println("  Registered Voters: " + registeredVoters);
        System.out.println("  Votes Cast: " + votedCount);
        System.out.println("  Pending Votes: " + (registeredVoters - votedCount));
        if (registeredVoters > 0) {
            double turnout = (votedCount * 100.0) / registeredVoters;
            System.out.printf("  Voter Turnout: %.1f%%\n", turnout);
        }

        System.out.println("\n🗳️  Vote Breakdown:");
        System.out.println("─────────────────────────────────────────────────────");

        // Sort candidates by vote count (descending)
        List<Candidate> sortedCandidates = new ArrayList<>(candidates);
        sortedCandidates.sort((c1, c2) -> Integer.compare(c2.getVoteCount(), c1.getVoteCount()));

        for (int i = 0; i < sortedCandidates.size(); i++) {
            Candidate candidate = sortedCandidates.get(i);
            double percentage = totalVotes > 0 ? (candidate.getVoteCount() * 100.0) / totalVotes : 0;

            String bar = createProgressBar(percentage);
            String medal = i == 0 && candidate.getVoteCount() > 0 ? "🏆 " : "   ";

            System.out.printf("%s%s\n", medal, candidate.getName());
            System.out.printf("   %s (%d votes, %.1f%%)\n",
                    candidate.getParty(), candidate.getVoteCount(), percentage);
            System.out.println("   " + bar);
            System.out.println();
        }

        // Display winner
        if (totalVotes > 0) {
            Candidate winner = sortedCandidates.get(0);
            if (winner.getVoteCount() > 0) {
                System.out.println("─────────────────────────────────────────────────────");
                System.out.println("🏆 WINNER: " + winner.getName() + " (" + winner.getParty() + ")");
                System.out.println("   with " + winner.getVoteCount() + " votes");
                System.out.println("─────────────────────────────────────────────────────");
            }
        } else {
            System.out.println("\n⚠️  No votes have been cast yet.");
        }
    }

    // Create a visual progress bar
    private String createProgressBar(double percentage) {
        int barLength = 40;
        int filled = (int) ((percentage / 100.0) * barLength);
        StringBuilder bar = new StringBuilder("[");

        for (int i = 0; i < barLength; i++) {
            if (i < filled) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        bar.append("]");
        return bar.toString();
    }

    // Display all registered voters
    public void displayVoters() {
        System.out.println("\n=== REGISTERED VOTERS ===");

        if (voters.isEmpty()) {
            System.out.println("No voters registered yet.");
            return;
        }

        System.out.println("\nTotal Registered: " + voters.size());
        System.out.println("─────────────────────────────────────────────────────");

        for (Voter voter : voters.values()) {
            System.out.println(voter);
        }
    }

    // Main menu
    public void displayMenu() {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║       VOTING SYSTEM SIMULATOR - MAIN MENU             ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println("1. Register Voter");
        System.out.println("2. Cast Vote");
        System.out.println("3. Display Results");
        System.out.println("4. View Registered Voters");
        System.out.println("5. Exit");
        System.out.print("\nEnter your choice (1-5): ");
    }

    // Run the application
    public void run() {
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║    WELCOME TO THE VOTING SYSTEM SIMULATOR             ║");
        System.out.println("║    Secure and Transparent Election Management         ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");

        while (true) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    registerVoter();
                    break;
                case "2":
                    castVote();
                    break;
                case "3":
                    displayResults();
                    break;
                case "4":
                    displayVoters();
                    break;
                case "5":
                    System.out.println("\n✓ Thank you for using the Voting System!");
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("❌ Invalid choice. Please enter 1-5.");
            }

            // Pause before showing menu again
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }

    // Main method
    public static void main(String[] args) {
        VotingSystemSimulator system = new VotingSystemSimulator();
        system.run();
    }
}