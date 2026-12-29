package LeetCode.BinarySearch;

/*
 * P410. Split Array Largest Sum - Hard
 * 
 * Given an integer array nums and an integer k, split nums into k non-empty 
 * subarrays such that the largest sum of any subarray is minimized.
 * 
 * Return the minimized largest sum of the split.
 * 
 * A subarray is a contiguous part of the array.
 * 
 * Constraints:
 * > 1 <= nums.length <= 1000
 * > 0 <= nums[i] <= 10^6
 * > 1 <= k <= min(50, nums.length)
 * 
 * Approach - DP + Prefix Sum, Binary Search
 */
public class P410SplitArrayLargestSum {

	public static void main(String[] args) {
		int[] nums = { 7, 2, 5, 10, 8 };
		int k = 2; // 18

//		int[] nums = { 1, 2, 3, 4, 5 };
//		int k = 2; // 9

//		int[] nums = { 1, 4, 4 };
//		int k = 3; // 4

//		int[] nums = { 0, 0 };
//		int k = 1; // 0

		int largestSumBinarySearch = splitArrayBinarySearch(nums, k);
		System.out.println("Binary Search: The minimized largest sum after splitting the array into k subarrays is: "
				+ largestSumBinarySearch);

		int largestSumTabulation = splitArrayTabulation(nums, k);
		System.out.println("Tabulation: The minimized largest sum after splitting the array into k subarrays is: "
				+ largestSumTabulation);

		int largestSumMemoized = splitArrayMemoized(nums, k);
		System.out.println("Memoization: The minimized largest sum after splitting the array into k subarrays is: "
				+ largestSumMemoized);
	}

	// Binary Search
	// The problem satisfies the property that we can guess the answer (the minimum
	// largest subarray value) and check if that value was too high or too low, thus
	// narrowing the search space. The goal is to find the minimum largest subarray
	// sum with m subarrays. Instead of finding the answer directly, we try to guess
	// the answer (say X), and check whether this particular value could be the
	// largest subarray sum with m subarrays. If this is possible, we can check all
	// values for X >= 0, and the first value that satisfies the condition will be
	// the answer. Thus, we repeatedly solve the following problem to find the
	// minimum largest subarray sum needed to split nums into m subarrays:
	// Given an array of n integers and a value X, determine the minimum number of
	// subarrays the array needs to be divided into such that no subarray sum is
	// greater than X.
	// If the minimum number of subarrays required is less than or equal to k then
	// the value X could be the largest subarray sum.
	// The solution to this newly defined problem is as follows:
	// > First, make sure X is greater than or equal to the maximum element in the
	// array. Otherwise, no solution would be possible because we cannot divide an
	// element.
	// > Start from 0th index and keep adding elements to sum only if adding the
	// element does not make sum greater than X.
	// > If adding the current element would make the sum > X then we have to split
	// the subarray here. So we will increment the number of splits required
	// (splitsRequired) and set sum to the value of current element (signifying that
	// the current subarray only contains the current element).
	// > Once we traverse the whole array, return splitsRequired + 1. This is the
	// minimum number of subarrays required.
	// The value of X can be as large as the sum of integers in the given array.
	// Hence, checking for all values of X is not feasible. The key observation is
	// that if we are able to split the array into m or fewer subarrays for a value
	// X then we will also be able to do it for any value > X. Similarly, if it's
	// not possible for a value X it'll not be possible to have m or fewer splits
	// for any value < X. Therefore, instead of searching linearly for X, we can do
	// a binary search. If we can split the array into m or fewer subarrays, all
	// with a sum that is <= X then we try a smaller value for X otherwise we will
	// try a larger value for X. Each time we will select X so that we reduce the
	// size of the search space by half.
	// getSplitsGivenSum(nums, x) <= m asks: "Can I split the array into at most m
	// parts, each with sum ≤ x?"
	// The answer is monotonic:
	// x: ...    16 17 18 19 20 21 ...
	// feasible? N  N  Y  Y  Y  Y
	// 				   ↑
	// 				first Y = answer
	// The binary search finds that first Y
	// Why the first Y must be a real subarray sum?
	// We call it x*, and take the split the greedy produces for it. Every part has
	// sum <= x*. Suppose no part sums to exactly x*. Since the values are integers,
	// every part is then <= x* - 1. The same split would work for the limit x*-1,
	// making it feasible too. That contradicts x* being the smallest feasible
	// value. So at least one part sums to exactly x*.
	// Example: nums = [7,2,5,10,8], m = 2
	// mid	greedy  split	parts	feasible?
	// 21	[7,2,5] [10,8]		2	Y
	// 15	[7,2,5] [10] [8]	3	N
	// 18	[7,2,5] [10,8]		2	Y
	// 16	[7,2,5] [10] [8]	3	N
	// 17	[7,2,5] [10] [8]	3	N
	// 21 is feasible but isn't the sum of any part (they are 14 and 18). The search
	// therefore keeps going lower until it reaches 18, which is 10 + 8.
	// Two details 
	// > Fewer than m parts is fine. You can cut a part further until
	// there are exactly m. With non-negative numbers, this never increases the
	// largest sum, and m <= n ensures there are enough elements.
	// > left = maxElement matters. The greedy assumes every single element fits
	// within the limit. With a smaller limit, it would start a new part with an
	// element that is already too big and give a wrong count.
	// Time complexity - O(nlogS), the total number of iterations in the binary
	// search in log(S), and for each such iteration, call getSplitsGivenSum which
	// takes O(n) time. Hence, the time complexity is O(nlogS).
	// Space complexity - O(1)
	private static int splitArrayBinarySearch(int[] nums, int k) {
		int max = 0;
		int sum = 0;

		for (int num : nums) {
			sum += num;
			max = Math.max(max, num);
		}

		if (k == 1) {
			return sum;
		}

		// Define the left and right boundary of binary search
		int start = max;
		int end = sum;

		while (start <= end) {
			// Find the mid value
			int mid = start + ((end - start) >> 1);

			// Find the minimum splits. If splits required is > k then move right
			if (getSplitsGivenSum(mid, nums) > k) {
				start = mid + 1;
			} else { // Move left if splits required is >= m i.e. smaller values.
				end = mid - 1;
			}
		}
		return start;
	}

	private static int getSplitsGivenSum(int sum, int[] nums) {
		int splits = 0;
		int curr = 0;

		for (int num : nums) {
			curr += num;

			if (curr > sum) {
				splits++;
				curr = num;
			} else if (curr == sum) {
				splits++;
				curr = 0;
			}
		}
		if (curr > 0) {
			splits++;
		}
		return splits;
	}

	// DP: Bottom-Up
	// In the previous approach, the recursive calls incurred stack space. This can
	// be avoided by using iterative approach which is generally faster than the
	// top-down approach. We follow a similar approach as previous one but in a
	// reverse manner. Here, we will use the same recurrence relation and the base
	// case as we used in the previous approach. The difference lies in the way of
	// filling the memoization table dp. In the top-down implementation, we visited
	// each subproblem by making recursive calls until we reached a base case.
	// Whereas in the bottom-up implementation, we will use 2 for loops to iterate
	// over every subproblem (index, subarrayCount), starting from the base case
	// (subarrayCount == 1). We will iterate subarrayCount from 1 to k, and for each
	// value, we will find the largest minimum subarray sum for every range [index,
	// n - 1], where index varies from 0 to n-1.
	// The memo dp table dp[index][subarrayCount] will store the result for the
	// subproblem (index, subarrayCount).
	// We need to find the value of dp[0][k] which represents the minimum largest
	// subarray sum starting at index 0 with m subarrays. We know the result for the
	// base cases. To fill the dp array, we will iterate subarrayCount over the
	// range [1, m] (starting at 1 because that is the base case) and iterate index
	// over the range [0, n-1]. For each value of subarrayCount and index we update
	// dp[index][subarrayCount]:
	// > As the sum of the elements between currIndex and the end of the array if we
	// are at a base case (subarrayCount = 1).
	// > Otherwise, we will use the recurrence relation and the results from
	// previously solved subproblems to calculate memo[index][subarrayCount].
	// Time complexity - O(n^2*k), where n = length and k = number of subarrays.
	// Each state is defined by the values index and subarrayCount. Thus, there are
	// N*M possible states, and we must visit almost every state in order to solve
	// the original problem. Each state (subproblem) requires O(n) time because we
	// have a loop from index to N - subarrayCount. As we've stored the result in
	// the table memo, any repeated calls will only require constatnt time
	// Space complexity - O(n*m) as we use a dp table of size n*k.
	private static int splitArrayTabulation(int[] nums, int k) {
		int n = nums.length;

		// Store the prefix sum of nums array
		int[] prefixSum = new int[n + 1];
		for (int i = 0; i < n; i++) {
			prefixSum[i + 1] = prefixSum[i] + nums[i];
		}

		int[][] dp = new int[n][k + 1];

		for (int j = 1; j <= k; j++) {
			for (int index = 0; index < n; index++) {
				// Base case: If there is only 1 subarray left, then all of the remaining
				// numbers must go in the current subarray. So we return sum of remaining.
				if (j == 1) {
					dp[index][1] = prefixSum[n] - prefixSum[index];
					continue;
				}

				// Otherwise, use the recurrence relation to determine the minimum largest
				// subarray sum between index and the end of the array with subarrayCount
				// subarrays remaininig.
				int minSum = Integer.MAX_VALUE;
				for (int i = index; i <= n - j; i++) {
					// Store the sum of the 1st subarray.
					int firstSum = prefixSum[i + 1] - prefixSum[index];

					// from k = 2 onwards, memo[i+1][k-1] has already been computed as we started
					// with k = 1 or base case.
					int largestSum = dp[i + 1][j - 1];

					// Find the max subarray sum for the current 1st split.
					// And then find the minimum among all possible combinations.
					minSum = Math.min(minSum, Math.max(firstSum, largestSum));

					// since nums[i] >= 0, firstSplitSum never decreases as i grows. Every later
					// split has a maximum of at least firstSplitSum, so none can beat the current
					// best.
					if (firstSum >= minSum) {
						break;
					}
				}
				dp[index][j] = minSum;
			}
		}
		return dp[0][k];
	}

	// DP: Top-Down
	// We've an array of n non-negative integers which must split into m subarrays.
	// We split it in such a way that the largest sum of the subarray among these m
	// subarrays is minimized. While dividing the array, one can observe that for
	// each integer, there are 2 options: we either add it to the current subarray
	// or start a new subarray with it (as long as subarray count <= m). The max
	// number of possible combinataions is (n-1)C(m-1) (as we must split the array
	// at m-1 positions to obtain m subarrays, and there are n - 1 positions where
	// the array can be split). Brute force approach is to enumerate every possible
	// combination and select the combination with the smallest maximum sum
	// subarray. As per constraints, the worst-case scenario will have 999C49
	// (n=1000, k=50) combinations, which is very large. So we try an optimized
	// approach.
	// There are 2 characteristics of this problem. First, as we iterate over each
	// element, we must decide whether to add the element to the current subarray or
	// to start a new subarray. This decision depends on the number of subarray
	// we've already made. Hence, each new decision we make is affected by the
	// previous decisions. These are 2 common characteristics of dynamic programming
	// problems, and as such we will first approach this via DP.
	// We start with the 1st subarray, which can have a range like [0, i]. We need
	// to find the value of index i. Once i is decided, we can find the sum for the
	// 1st subarray sum[0, i] and the largest sum subarray for array in the range
	// [i+1, n-1] with m - 1 subarrays. This way we are able to divide the problem
	// into smaller subproblems. Now to find optimal value of i, we try every
	// possible value of i. We can try every possible subarray and then recursively
	// solve the problem for the remaining array.
	// We define the recurrence relation F[currIndex, subarrayCount] to be the
	// minimum largest subarray sum for the array [currIndex, n-1] with
	// subarrayCount subarrays, we can write it in following way:
	// F[currIndex, subarrayCount] = min(max(sum[currIndex, i], F[i+1,
	// subarrayCount-1])), for all i in range [currIndex, n - subarrayCount].
	// Here function f = getMinimumLargestSplitSum or getMinSum.
	// For the expression max(sum[currIndex, i], F[i+1, subarrayCount-1]):
	// F[i+1, subarrayCount - 1] is the smallest possible largest sum subarray in
	// the range [i+1, n-1] with subarrayCount - 1 subarrays.
	// sum[currIndex, i] is sum of the current subarray in the range [currIndex, i]
	// We take the max of these 2 values, the whole expression is the largest sum
	// subarray in the range [currIndex, n-1] with subarrayCount subarrays, when we
	// make the 1st split at index i.
	// To find the optimal place to split the array, we calculate this for all i in
	// the range [currIndex, n - subarrayCount] and take the minimum value as the
	// result.
	// Optimization: We decide the range for i as [currIndex, n - subarrayCount]
	// instead of [currIndex, n - 1] this is because we need to divide the array
	// into exactly m subarrays. Hence, if i goes beyond n - subarrayCount we won't
	// be able to make m subarrays even if we only place a single element in each of
	// the remaining subarrays.
	// Base case: we calculate the result for the subproblem without using the above
	// recurrence relation by simply reyuting the result instead of making further
	// recursive calls. When there is only 1 subarray remaining, all of the numbers
	// remaining must go in that subarray, so we simply return the sum of the
	// numbers between currIndex and the end of the array.
	// Memoization: The recursive approach will have repeated subproblems. We may
	// come across nodes which are repeat subproblems already solved before. To
	// avoid spending time recalculating the results for previously seen
	// subproblems, the first time we calculate the minimum largest sum for a
	// certain range and number of subarrays, we will store the value in an array.
	// If we need to calculate the result for same range and subarray count we can
	// do it in constant time.
	// Note: While traversing i, once firstSum is found > minSum, it's impossible to
	// find a better minSum as firstSum will only continue to increase (all numbers
	// are non-negative) and so does the recursively calculated sum (?). We prune
	// the search by breaking when firstSum >= minSum.
	// Time complexity - O(n^2*k), n is the length of the array and k = subarray
	// count. Each state is defined by the values currIndex and subarrayCount.
	// Hence, there are N*M possible states, and we must visit almost every state in
	// order to solve the problem. Each state (subproblem) requires O(N) time as we
	// have a for loop from index to n - subarrayCount. Hence it takes O(n^2*k).
	// Space complexity - O(n*k), as the memoization results are stored in the dp
	// memo table with size n*k. The stack space in the recursion is equal to the
	// maximum number of active functions which can be equal to k as we only make a
	// recursive call when splitting the array and we do not make a recursive call
	// when there is only 1 subarray remaining.
	public static int splitArrayMemoized(int[] nums, int k) {
		int n = nums.length;

		// The ith index of prefixSum will have the sum of the range [0, i-1] with
		// prefixSum[0] = 0. The prefixSum array is efficient in base cases.
		int[] prefixSum = new int[n + 1];
		for (int i = 0; i < n; i++) {
			prefixSum[i + 1] = prefixSum[i] + nums[i];
		}

		int[][] dp = new int[n][k + 1];
		// We start with index = 0 and number of subarrays as k, which is the subarray
		// with range [0, n-1] and m subarrays.
		return getMinSum(0, k, prefixSum, dp);
	}

	private static int getMinSum(int index, int k, int[] prefixSum, int[][] dp) {
		int n = prefixSum.length - 1;

		if (dp[index][k] != 0) {
			return dp[index][k];
		}

		// Base case: if the subarrayCount is 1, then all the remaining number must go
		// in the current subarray. We avoid further recursive calls and return the sum
		// of numbers between index and the end of the array.
		if (k == 1) {
			return dp[index][k] = prefixSum[n] - prefixSum[index];
		}

		int minSum = Integer.MAX_VALUE;

		// Otherwise, we use recurrence relation to determine the minimum largest
		// subarray sum between index and the end of the array with subarrayCount
		// subarrays remaining.
		for (int i = index; i <= n - k; i++) {
			// The sum of the elements in current subarray
			int firstSum = prefixSum[i + 1] - prefixSum[index];

			// We calculate the minimum largest subarray sum from the remaining elements via
			// recursive call and then find the max of first sum with this calculated sum.
			// This max sum of the 2 values will be the largest subarray sum if the 1st
			// subarray is [currIndex, i]. This is the max subarray sum for the current 1st
			// split.
			// We then find the minimum among all possible combinations.
			minSum = Math.min(minSum, Math.max(firstSum, getMinSum(i + 1, k - 1, prefixSum, dp)));

			// since nums[i] >= 0, firstSplitSum never decreases as i grows. Every later
			// split has a maximum of at least firstSplitSum, so none can beat the current
			// best. The minSum might had been set by then.
			if (firstSum >= minSum) {
				break;
			}
		}

		return dp[index][k] = minSum;
	}

}
