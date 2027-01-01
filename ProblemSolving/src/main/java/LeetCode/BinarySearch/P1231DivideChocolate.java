package LeetCode.BinarySearch;

import java.util.Arrays;

/*
 * P1231. Divide Chocolate - Hard
 * 
 * You have one chocolate bar that consists of some chunks. Each 
 * chunk has its own sweetness given by the array sweetness.
 * 
 * You want to share the chocolate with your k friends so you start cutting the chocolate 
 * bar into k + 1 pieces using k cuts, each piece consists of some consecutive chunks.
 * 
 * Being generous, you will eat the piece with the minimum 
 * total sweetness and give the other pieces to your friends.
 * 
 * Find the maximum total sweetness of the piece you can get by cutting the chocolate bar optimally.
 * 
 * Constraints:
 * > 0 <= k < sweetness.length <= 10^4
 * > 1 <= sweetness[i] <= 10^5
 * 
 * Approach - Binary Search, DP + Prefix Sum (TLE)
 */
public class P1231DivideChocolate {

	public static void main(String[] args) {
		int[] sweetness = { 1, 2, 3, 4, 5, 6, 7, 8, 9 };
		int k = 5; // 6

//		int[] sweetness = { 5, 6, 7, 8, 9, 1, 2, 3, 4 };
//		int k = 8; // 1

//		int[] sweetness = { 1, 2, 2, 1, 2, 2, 1, 2, 2 };
//		int k = 2; // 5

		int maxSweetnessBinarySearch = maximizeSweetnessBinarySearch(sweetness, k);
		System.out.println("Binary Search: The max sweetness of the min total sweetness of the bar is: "
				+ maxSweetnessBinarySearch);

		int maxSweetnessTabulation = maximizeSweetnessTabulation(sweetness, k);
		System.out.println(
				"Tabulation: The max sweetness of the min total sweetness of the bar is: " + maxSweetnessTabulation);

		int maxSweetnessMemoization = maximizeSweetnessMemoization(sweetness, k);
		System.out.println(
				"Memoization: The max sweetness of the min total sweetness of the bar is: " + maxSweetnessMemoization);
	}

	// Binary Search
	// We cut the chocolate bar into k+1 pieces having 1 or more consecutive chunks.
	// The sweetness value of piece = total sweetness of all chunks in the piece,
	// and we receive the piece with the minimum total sweetness. The goal is to
	// maximize the sweetness of the piece that we take. We find the maximum
	// possible minimum sum of all subarrays after dividing the array into k+1
	// contiguous subarrays. This seems an optimization problem, where we need to
	// find the best cutting plan. The cutting plan is the plan that distributes k+1
	// contiguous pieces of chocolate bar with no leftover chunks of chocolate.
	// In every distinct cutting plan, there is always a minimum value (sweetness of
	// the chocolate piece for us). Hence, we have a collection of all possible
	// minimum values - we call it workable value from all cutting plans. Likewise,
	// we call any minimum value that cannot result from a valid cutting plan an
	// unworkable value.
	// Example - for a chocolate bar, we've i cutting plans and the collection of
	// all workable values is [a,b,c,d]. All other numbers beside this set is
	// unworkable. Y(a) N Y(b) Y(c) N Y(d) N. The goal is to find the maximum
	// workable value among all this workable values (a,b,c,d).
	// One may use a brute force approach and try every possible combination ok k
	// cuts from n-1 positions where the chocolate bar can be cut, and then select
	// the combination that results in us getting a piece with the max minimum
	// sweetness. However, there can be (n-1)Ck ways to cut the bar k times, and
	// many of the combinations may lead to same minimum sweetness value, so this
	// isn't efficient. However, since we are only interested in the minimum
	// sweetness value, rather than trying every possible combination of cuts, we
	// could instead try every possible minimum sweetness value.
	// We can start with a large number x which must be unworkable, for example the
	// sum of total sweetness + 1, or x = sum(sweetness) + 1. Since this number is
	// larger than the sweetness of the entire chocolate bar, there is no way we can
	// cut a piece with the sweetness of this number from the bar. Therefore, x and
	// all larger number must be unworkable. The task is to reduce x by 1 each time
	// until x becomes a workable value; this will be the answer.
	// This makes us no longer need to optimize the cutting plan. We can just try
	// every value to see if it works or not, and we will still find the final
	// answer. We convert this optimization problem into a decision problem based as
	// a series of yes-no questions.
	// We shouldn't celebrate this early. There are 2 questions for this new
	// decision problem:
	// > Given a minimum sweetness x, how do we check if a cutting plan exists? That
	// is, to answer the yes-no questions above.
	// > Is there a more efficient method to find the maximum workable value x?
	// For 1st, a straightforward approach to verify if a cutting plan works is as
	// follows. Once we have selected a minimal sweetness x to test, we just need to
	// traverse the chocolate bar chunk by chunk and sum the sweetness. Once the
	// total sweetness of a piece reaches x (sum >= x), then we cut the current
	// piece off of the bar and start with the next. Since we just want to see if
	// the cutting plan works in the best case, we don't need to add any more chunks
	// to a piece once it reaches the minimum sweetness x.
	// For this approach, there are 2 possible ending conditions:
	// 1. We reach the end of the chocolate bar.
	// 2. Everyone has a piece with sweetness no less than (>=) x.
	// Thus, if we meet the 1st ending condition and not everyone has received a
	// chunk of chocolate, the we know x is not a workable value. On the other hand,
	// if we meet the second ending condition, then we know that x is a workable
	// value.
	// Example: If we have chocolate bar of 9 chunks: [1,2,3,4,5,6,7,8,9] and we
	// need to cut it into 5 pieces for me and friends. We determine the min x
	// (workable value). We consider x = 5 or every piece should have a combined
	// sweetness of at least 5. We start from left side of the bar and count the
	// total sweetness accumulated so far. We ensure this piece has sweetness >= 5.
	// We take the 3rd chunk into account, the total sweetness = 6 which is not less
	// than (>=) 5. We cut this piece and give it to 1st person. For 2nd person, we
	// pick up from where we just cut the chocolate and start counting chunks. Again
	// ensure the piece has a total sweetness >= 5. At 5th chunk sweetness = 9 (4+5)
	// which is >= 5 so we give it off. We then give 6th chunk with sweetness = 6 to
	// 3rd, 7th chunk having sweetness = 7 to 4th and 8th and 9th chunk having
	// sweetness = 8+9 = 17 to 5th person. Hence, every person gets sweetness >= 5.
	// Now we know that 5 works, we try a larger value.
	// We select 8 as the min value. So every piece should have a sweetness >= 8.
	// The 1st person receives uptil 4th chunk with sweetness 1+2+3+4 = 10, 2nd
	// person receives uptil 6th chunk with sweetness 5+6 = 11, 3rd person receives
	// uptil 8th chunk with sweetness 7+8 = 15, and 4th person receives the last
	// chunk with sweetness = 9. The last person doesn't have a piece with sweetness
	// >= 9. This means we cannot cut the chocolate with minimum sweetness = 8.
	// We understood how to cut the chocolate with any given minimum value. We move
	// on to the 2nd question: Is there a better method of searching for the optimal
	// minimum value?
	// A key observation that we can make from the 1st example is:
	// If a cutting plan with the minimum value of x exists, then there also exists
	// a cutting plan with the minimum value of x-1. In other words, since 5 is a
	// workable value, 4 is guaranteed to be a workable value (the last friend may
	// receive more sweetness). In the cutting plan for value x, every piece has
	// sweetness no less than (>=) x, which is no less than (>=) x-1 as well, so the
	// cutting plan for the value of x will automatically work for the value of x-1.
	// We're asked to find the cutting plan where the minimum sweetness piece has a
	// value of exactly x, but this plan doesn't guarantee that. For instance, in
	// the first example, 5 was a workable value, but none of the pieces had a value
	// of exactly 5. So how to handle this special case?
	// Example, 3 people share a chocolate bar that consists of 3 chunks of
	// sweetness 8. If we set 8 as the minimum value, we can find a workable cutting
	// plan and this plan has the exact minimum value 8. However, if we set 6 as the
	// minimum value, the original cutting plan for a minimum value of 8 still works
	// for 6, but we can not find any piece with the sweetness of exactly 6.
	// Fortunately, we do not need to worry about the special case. The reason is
	// that when a fixed cutting plan with a minimal value x exists but we can not
	// find a single piece with the sweetness of exactly x, it means that every
	// piece has a sweetness > x. Thus, the minimum sweetness in this cutting plan
	// must be a workable value.
	// Hence, once we find a cutting plan with a minimum workable value of x, there
	// are only 2 possible scenarios:
	// 1. There exists a piece with a sweetness of exactly x.
	// 2. There doesn't exist a piece with an exact sweetness of x. However, a
	// workable value exists that is > x.
	// Note that we don't need to worry about the possibility of there always being
	// a larger workable value. This is because if the minimum value of x doesn't
	// work, then the value of x+1 also will not work. Similarly, according to the
	// previous law, if x works, then x - 1 will work. The visual presentation:
	// ... m-2(Y) m-1(Y) <- m(Y). n(N) -> n+1(N) n+2(N) ...
	// Therefore, the workable values (the sweetness we can get) distribute like
	// below, we are supposed to get the maximum workable value among all workable
	// values: Y Y Y | N N N --> min_Val, | cuts maximum workable min val.
	// This quality, a division of the workable and unworkable values at the optimal
	// value, tells us that binary search is a promising method.
	// We see how we can apply binary search to solve the problem. Anytime we
	// approach a problem using binary search, we should consider these 3 common
	// questions:
	// > What is the search space?
	// > How can we reduce the search space?
	// > When can we return the result?
	// We check this one by one. The boundaries of the search space are the minimum
	// possible answer (lower boundary) and the maximum possible answer (upper
	// boundary). So, binary search will not miss any possible workable value.
	// In this problem, the left boundary left is the minimum of sweetness, that is
	// left = min(sweetness), since left is the smallest possible sweetness for this
	// piece of chocolate (there is no piece with sweetness < left)
	// The right boundary, right is the total sweetness of the chocolate bar (total)
	// divided by the number of people k+1, or total / (k+1). It's the largest
	// possible sweetnesss we can get for ourselves. Note that if the sweetness of
	// the chunk for us is > this value, say total/(k+1) + 1, this will still be the
	// smallest sweetness. Then, total sweetness is no less than (>=)
	// (total/(k+1)+1)*(k+1) which is strictly larger than total, meaning any value
	// > total / (k+1) is impossible. Therefore , the optimal minimum sweetness must
	// be within left = min(sweetness) and right = total/(k+1).
	// Below is for while(left < right) and not while(left <= right)
	// We're looking for the max possible value, thus the middle value should be mid
	// = (left+right+1)/2. If we can cut the chocolate into k+1 pieces and every
	// piece has a sweetness no less than (>=) mid, this means mid is a workable
	// value and that there may exist a larger workable value. Thus, we can
	// eliminate the search space [left, mid) and continue searching on the
	// remaining interval [mid, right]. Accordingly, we will reassign the left
	// boundary left = mid.
	// On the other hand, if we can't cut the chocolate bar into k+1 pieces with
	// sweetness no less than mid, this means the current value mid is too large. So
	// we eliminate the search space [mid, right] and continue searching on the
	// remaining half [left, mid) containing values < mid. Therefore, we reassign
	// the right boundary, right = mid - 1.
	// Why do we use mid = (left+right+1)/2 here instead of mid = (left+right)/2?
	// To understand we use example Y Y Y (left) N (right) N
	// mid = (left+right)/2 --> mid and mid = (left+right+1)/2 --> mid
	// Consider the case where left is already at the maximum workable value and
	// right is the minimum unworkable value. We are only 1 step away from finishing
	// the binary search. If we use mid = (left+right)/2, then mid will be equal to
	// left for which a workable plan exists. According to the rule for search space
	// reduction, we set left = mid for the next search. Thus, the new search space
	// is [mid, right] = [left, right], which is same as the previous search space
	// which leads to forever loop.
	// However, using mid = (left+right+1)/2 means we will now set mid = right
	// instead. Since, the new mid is not workable, we will create the new search
	// space according to the rule, [left, mid - 1] = [left, left]. Since the left
	// boundary and right boundary are equal, we can stop the binary search and
	// return either boundary as the correct answer.
	// Time complexity - O(nlogS/(k+1)), where n = number of chunks and S = total
	// sweetness of the bar. The lower and upper bounds are min(sweetness) and
	// S/(k+1) respectively. In the worst case (very small k), the right boundary ~
	// S, and the left boundary = 1. The the maximum possible time complexity for a
	// single binary search is O(logS). For every single search, we need to traverse
	// the chocolate bar in order to allocate chocolate chunks to everyone, which
	// takes O(n) time.
	// Space complexity - O(1), for every search we just need to count the number of
	// friends who receive a piece of chocolate with enough sweetness, and the total
	// chocolate sweetness for the current friend which takes constant space.
	private static int maximizeSweetnessBinarySearch(int[] sweetness, int k) {
//		int min = Arrays.stream(sweetness).min().getAsInt(); // slow
//		int sum = Arrays.stream(sweetness).sum();

		int min = Integer.MAX_VALUE;
		int sum = 0;

		for (int sweet : sweetness) {
			sum += sweet;
			min = Math.min(min, sweet);
		}

		// Initialize left and right boundaries.
		int start = min;
		int end = sum / (k + 1); // sum / number of people

		while (start <= end) {
			// We get the middle sweetness sum between left and right boundaries.
			int mid = start + ((end - start) >> 1);

			// We check if we successfully give everyone a piece of chocolate with sweetness
			// no less than (>=) mid, and eliminate the search space by half.
			if (getChocolatePieces(sweetness, mid) >= k + 1) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}
		// Since we've upper bounded binary search we subtract 1 and return.
		return start - 1;
	}

	private static int getChocolatePieces(int[] sweetness, int sum) {
		// pieces = number of people that have a piece of chocolate of sweetness >= sum.
		int pieces = 0;
		// curr is the total sweetness for the current person.
		int curr = 0;

		// Start assigning chunks to friends.
		for (int sweet : sweetness) {
			curr += sweet;

			// If the total sweetness for a friend is no less than (>=) mid, meaning we have
			// done with that friend and should move on to assign chunks to next person.
			if (curr >= sum) {
				curr = 0;
				pieces++;
			}
		}

		return pieces;
	}

	// DP: Bottom-UP: TLE
	private static int maximizeSweetnessTabulation(int[] sweetness, int k) {
		int n = sweetness.length;

		int[] prefixSum = new int[n + 1];

		for (int i = 0; i < n; i++) {
			prefixSum[i + 1] = prefixSum[i] + sweetness[i];
		}

		int[][] dp = new int[n][k + 2];

		for (int j = 1; j <= k + 1; j++) {
			for (int index = 0; index < n; index++) {
				if (j == 1) {
					dp[index][1] = prefixSum[n] - prefixSum[index];
					continue;
				}

				int maxSum = Integer.MIN_VALUE;

				for (int i = index; i <= n - j; i++) {
					int firstSum = prefixSum[i + 1] - prefixSum[index];

					int remainingSum = dp[i + 1][j - 1];

					maxSum = Math.max(maxSum, Math.min(firstSum, remainingSum));

					if (maxSum < firstSum) {
						break;
					}
				}
				dp[index][j] = maxSum;
			}
		}
		return dp[0][k + 1];
	}

	// DP: Top-Down: TLE
	public static int maximizeSweetnessMemoization(int[] sweetness, int k) {
		int n = sweetness.length;
		int[] prefixSum = new int[n + 1];

		for (int i = 0; i < n; i++) {
			prefixSum[i + 1] = prefixSum[i] + sweetness[i];
		}

		int[][] dp = new int[n][k + 2];

		return getMaxSweetness(0, k + 1, prefixSum, dp);
	}

	private static int getMaxSweetness(int index, int k, int[] prefixSum, int[][] dp) {
		if (dp[index][k] != 0) {
			return dp[index][k];
		}

		int n = prefixSum.length - 1;

		if (k == 1) {
			return dp[index][k] = prefixSum[n] - prefixSum[index];
		}

		int maxSum = Integer.MIN_VALUE;

		for (int i = index; i <= n - k; i++) {
			int firstSum = prefixSum[i + 1] - prefixSum[index];

			int laterSum = getMaxSweetness(i + 1, k - 1, prefixSum, dp);

			maxSum = Math.max(maxSum, Math.min(firstSum, laterSum));
			if (maxSum < firstSum) {
				break;
			}
		}

		return dp[index][k] = maxSum;
	}

}
