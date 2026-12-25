package LeetCode.BinarySearch;

/*
 * P1283. Find the Smallest Divisor Given a Threshold - Medium
 * 
 * Given an array of integers nums and an integer threshold, we will choose a positive 
 * integer divisor, divide all the array by it, and sum the division's result. Find the 
 * smallest divisor such that the result mentioned above is less than or equal to threshold.
 * 
 * Each result of the division is rounded to the nearest integer greater 
 * than or equal to that element. (For example: 7/3 = 3 and 10/2 = 5).
 * 
 * The test cases are generated so that there will be an answer.
 * 
 * Constraints:
 * > 1 <= nums.length <= 5 * 10^4
 * > 1 <= nums[i] <= 10^6
 * > nums.length <= threshold <= 10^6
 * 
 * Approach - Binary Search
 */
public class P1283FindTheSmallestDivisorGivenThreshold {

	public static void main(String[] args) {
		int[] nums = { 1, 2, 5, 9 };
		int threshold = 6;

//		int[] nums = { 44, 22, 33, 11, 1 };
//		int threshold = 5;

		int smallestDivisor = smallestDivisor(nums, threshold);
		System.out.println("The smallest divisor is: " + smallestDivisor);
	}

	// Binary Search
	// Intuition: We need to find the smallest possible divisor, thus we can start
	// from the smallest possible divisor and check if after dividing all the nums
	// array elements with this divisor, the division results sum does not exceed
	// the threshold, if it doesn't exceed then this will be the smallest divisor,
	// thus the answer. Otherwise, we increment divisor by 1 and do this step again.
	// The smallest possible divisor can be 1 but what about the largest? The
	// minimum value of threshold = nums array size as per constraints. If we divide
	// all elements with the largest element of the nums array then the result of
	// each division will be 1 and the sum of those divisions will become equal to
	// the nums array size, which is the minimum possible value of threshold, thus
	// the upper bound for the divisors is the maximum element of the nums array.
	// We can use binary search as we have a continuous value from 1 to maxElement
	// to find the max divisor such that sumDivision doesn't exceeds threshold.
	// Binary Search Intuition: In the iteration approach one has to iterate on all
	// possible divisors one by one, which isn't efficient. We need to optimize it.
	// During division, numerator / denominator, if we increase the denominator,
	// this result in decrease. So we have 2 points:
	// 1. If the sum of division results with current divisor is > the threshold,
	// then the sum will be greater for all divisors less than the current divisor
	// (because if we decrease the denominator the overall result will increase),
	// thus it suggests that one need to only search in right of current divisior
	// (i.e. numbers > current divisor).
	// 2. If the sum of division results with current divisor is <= threshold, then
	// the sum will be less for all divisors greater than current divisor (because
	// if we increase the denominator the overall result will decrease), thus we
	// have to search in left of current divisor (i.e. numbers <= current divisor).
	// These 2 points indicate that we can use binary search on the search space of
	// all possible divisors from 1 to maxElement.
	// Note: We may use divisionResult = ceil((1.0*number)/divisor) to get the
	// required result. But there is a cool trick to round off the result of the
	// division to the nearest integer >= result which avoids floating numbers and
	// the potential precision loss, using divisionResult = (number + divisor - 1) /
	// divisor.
	// Time complexity - O(nlogm), where n is number of elements in nums and m is
	// the max element. Every time we reduce the search space of possible divisors
	// by half, M -> M/2 -> M/4 -> ... -> 1. There are logM levels, thus we iterate
	// on only logM divisors. And for each divisor, we iterate on the whole nums
	// array to find the division result sum, which takes O(N) rime. Thus, for logM
	// divisors, overall it takes O(n*logm) time.
	// Space complexity - O(1)
	public static int smallestDivisor(int[] nums, int threshold) {
		int maxNum = 0;
		for (int num : nums) {
			maxNum = Math.max(maxNum, num);
		}
		int start = 1;
		int end = maxNum;

		// We binary search all possible divisors
		while (start <= end) {
			int mid = start + ((end - start) >> 1);

			// If threshold is exceeded with current divisor then increase the start to
			// get higher mid.
			if (checkSumDivisor(nums, mid) > threshold) {
				start = mid + 1;
			} else { // If threshold is not exceeded then decrease the end to get lower mid.
				end = mid - 1;
			}
		}

		return start;
	}

	// Returns the sum of division results with divisor.
	private static long checkSumDivisor(int[] nums, int divisor) {
		long sum = 0;

		// Divide all numbers of array and sum the result.
		for (int num : nums) {
			sum += (num + divisor - 1) / divisor;

//			sum += num / divisor;
//			if (num % divisor != 0) {
//				sum += 1;
//			}

//			if (sum % divisor == 0) {
//				sum += num / divisor;
//			} else {
//				sum += num / divisor + 1;
//			}

//			sum += Math.ceil((1.0 * num) / divisor);
		}
		return sum;
	}

}
