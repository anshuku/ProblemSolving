package LeetCode.Arrays.PrefixSum;

import java.util.HashMap;
import java.util.Map;

/*
 * P560. Subarray Sum Equals K - Medium
 * 
 * Given an array of integers nums and an integer k, return the total number of subarrays whose sum equals to k.
 * 
 * A subarray is a contiguous non-empty sequence of elements within an array.
 * 
 * Constraints:
 * > 1 <= nums.length <= 2 * 10^4
 * > -1000 <= nums[i] <= 1000
 * > -10^7 <= k <= 10^7
 * 
 * Approach - Prefix Sum + HashMap
 */
public class P560SubarraySumEqualsK {

	public static void main(String[] args) {
//		int[] nums = { 1, 1, 1 };
//		int k = 2;

//		int[] nums = { 1, 2, 3 };
//		int k = 3;

		int[] nums = { 1, 1, 1, 2, 3, 1, 2, 3, 1, 4 }; // 4
		int k = 5;

//		int[] nums = { -1, -1, 1 }; // 1
//		int k = 0;

		int subarrayCountPrefixSumMap = subarraySumPrefixSumMap(nums, k);
		System.out
				.println("Prefix Sum Map: The number of subarrays whose sum eqals k is: " + subarrayCountPrefixSumMap);

		int subarrayCountPrefixSumCount = subarraySumPrefixSumCount(nums, k);
		System.out.println(
				"Prefix Sum Count: The number of subarrays whose sum eqals k is: " + subarrayCountPrefixSumCount);

		int subarrayCountPrefixSumArray = subarraySumPrefixSumArray(nums, k);
		System.out.println(
				"Prefix Sum Array: The number of subarrays whose sum eqals k is: " + subarrayCountPrefixSumArray);
	}

	// Using HashMap
	// Idea: If the cumulative sum (sum[i] for sum upto ith index) up to 2 distinct
	// indices is the same, the sum of the elements lying between those indices is
	// 0. Extending this logic, if the cumulative sum upto 2 indices, i and j has a
	// difference of k i.e. if sum[i] - sum[j] = k, the sum of elements lying
	// between indices i and j is k.
	// Based on this idea, we use a hashmap frequency which is used to store the
	// cumulative sum upto all the indices possible along with the number of times
	// the same sum occurs. We store (sum i, number of occurrence of sum i). We
	// traverse nums and keep finding the cumulative sum and every time we encounter
	// a new sum, we make a new entry in the hashmap corresponding to that sum. If
	// the same sum reoccurs, we increment the count for that sum in the hashmap.
	// For every sum encountered, we check the number of times the sum = sum - k has
	// occurred already, as it'll determine the number of times a subarray with sum
	// k has occurred upto the current index. We increment the count by the same
	// amount. After processing the nums array, count stores the required result.
	// Also for single element = k, we store 0 with count = 1 in hashmap to get 1
	// count.
	// Time complexity - O(n), as we traverse nums array once.
	// Space complexity- O(n), for the map in worst case with n distinct entries.
	private static int subarraySumPrefixSumMap(int[] nums, int k) {
		int n = nums.length;

		Map<Integer, Integer> frequency = new HashMap<>();
		// 1 element = k, we store 0 with count = 1 in hashmap.
		frequency.put(0, 1);// for single elements

		int prefixSum = 0;

		int subarrayCount = 0;

		// the prefix sums are incrementally stored

		for (int i = 0; i < n; i++) {
			prefixSum += nums[i];

			subarrayCount += frequency.getOrDefault(prefixSum - k, 0);

			frequency.put(prefixSum, frequency.getOrDefault(prefixSum, 0) + 1);
		}

		return subarrayCount;
	}

	// Without space
	// Instead of considering all the start and end points and then finding the sum
	// of each subarray corresponding to these end points, we can directly find the
	// sum on the go while considering different end points. i.e. We can choose a
	// particular start point and while iterating over the end points, we can add
	// the element corresponding to the end point to the sum formed till now.
	// Whenever the sum equals k, we add 1 to the count value. We do so while
	// iterating over all end indices possible for every start index. Whenever, we
	// update the start index, we need to reset the sum value to 0.
	// Time complexity - O(n^2), as we consider every subarray possible.
	// Space complexity - O(1), constant space is used.
	private static int subarraySumPrefixSumCount(int[] nums, int k) {
		int n = nums.length;

		int subarrayCount = 0;

		for (int i = 0; i < n; i++) {
			int sum = 0;

			for (int j = i; j < n; j++) {
				sum += nums[j];
				if (sum == k) {
					subarrayCount++;
				}
			}
		}
		return subarrayCount;
	}

	// Cumulative Sum: Prefix Sum array
	// Instead of finding the sum of elements every time for every new subarray
	// considered, we can make use of a cumulative sum array, sum. Then, to
	// calculate the sum of elements lying between 2 indices, we can subtract the
	// cumualative sum corresponding to the 2 indices to obtain the sum directly,
	// instead of iterating over the subarray to obtain the sum.
	// We use the array sum, such that sum[i] stores the cumulative sum of nums
	// array upto the element corresponding to the (i-1)th index. Thus, to determine
	// the sum of elements of the subarray nums[i:j], we can directly use sum[j+1] -
	// sum[i].
	// Time complexity - O(n^2), Every possible subarray takes O(n^2) time. Finding
	// out the sum of any subarray takes O(1) time as we created the cumulative sum
	// array in O(n) time.
	// Space complexity - O(n), for prefix sum array.
	public static int subarraySumPrefixSumArray(int[] nums, int k) {
		int n = nums.length;
		int[] sum = new int[n + 1];

		for (int i = 1; i <= n; i++) {
			sum[i] = sum[i - 1] + nums[i - 1];
		}

		int subarrayCount = 0;

		for (int i = 0; i < n; i++) {
			for (int j = i + 1; j <= n; j++) {
				if (sum[j] - sum[i] == k) {
					subarrayCount++;
				}
			}
		}
		return subarrayCount;
	}

}
