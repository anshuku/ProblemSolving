package LeetCode.Arrays.TwoPointers;

import java.util.Arrays;

/*
 * P1099. Two Sum Less Than K - Easy
 * 
 * Given an array nums of integers and integer k, return the maximum sum such that there exists 
 * i < j with nums[i] + nums[j] = sum and sum < k. If no i, j exist satisfying this equation, return -1.
 * 
 * Constraints:
 * > 1 <= nums.length <= 100
 * > 1 <= nums[i] <= 1000
 * > 1 <= k <= 2000
 * 
 * Approach - 2 pointers, Binary Search, Counting sort
 * 
 * Always clarify the problem constraints and inputs during an interview. This helps choosing the right approach.
 * The 2 pointers approach is a good choice when the number of elements is large, and the range of possible values 
 * is not constrained. Also, if the input is already sorted, this approach provides a linear time and does not
 * requires additional memory.
 */
public class P1099TwoSumLessThanK {

	public static void main(String[] args) {
//		int[] nums = { 34, 23, 1, 24, 75, 33, 54, 8 };
//		int k = 60; // 58

//		int[] nums = { 10, 20, 30 };
//		int k = 15; // -1

//		int[] nums = { 5, 5, 5 };
//		int k = 15; // 10

//		int[] nums = { 704, 392, 364, 973, 835, 429, 68, 304, 11, 686, 331, 295, 187, 44, 796, 397, 923, 331, 403, 927,
//				245, 850, 418, 431, 97, 335, 325, 212, 353, 265, 383, 752, 165, 772, 434, 913, 809, 776, 396, 984, 794,
//				427, 604, 661, 301, 898, 977, 545, 968, 188, 795, 618, 863, 199, 376, 315, 128, 889, 505, 193 };
//		int k = 200; // 199

		int[] nums = { 358, 898, 450, 732, 672, 672, 256, 542, 320, 573, 423, 543, 591, 280, 399, 923, 920, 254, 135,
				952, 115, 536, 143, 896, 411, 722, 815, 635, 353, 486, 127, 146, 974, 495, 229, 21, 733, 918, 314, 670,
				671, 537, 533, 716, 140, 599, 758, 777, 185, 549 };
		int k = 1800; // 1794

		int[] nums2 = Arrays.copyOf(nums, nums.length);
		int[] nums3 = Arrays.copyOf(nums, nums.length);

		int maxSumLessThanKCountingSortBoolean = twoSumLessThanKCountingSortBoolean(nums, k);
		System.out.println(
				"Counting Sort Boolean: The maximum two sum less than k is " + maxSumLessThanKCountingSortBoolean);

		int maxSumLessThanKCountingSortInt = twoSumLessThanKCountingSortInt(nums, k);
		System.out.println("Counting Sort Int: The maximum two sum less than k is " + maxSumLessThanKCountingSortInt);

		nums = nums2;
		int maxSumLessThanK2Pointers = twoSumLessThanK2Pointers(nums, k);
		System.out.println("2 Pointers: The maximum two sum less than k is " + maxSumLessThanK2Pointers);

		nums = nums3;
		int maxSumLessThanKBinarySearch = twoSumLessThanKBinarySearch(nums, k);
		System.out.println("Binary Search: The maximum two sum less than k is " + maxSumLessThanKBinarySearch);
	}

	private static int twoSumLessThanKCountingSortBoolean(int[] nums, int k) {
		int size = Math.min(1001, k);
		boolean[] seen = new boolean[size];

		int maxSum = -1;

		for (int num : nums) {
			if (num < k) {
				if (seen[num] && 2 * num < k) {
					maxSum = Math.max(maxSum, 2 * num);
				}
				seen[num] = true;
			}
		}

		int start = 1;
		int end = size - 1;

		while (start < end) {
			if (start > k / 2) {
				break;
			}

			if (start + end >= k || !seen[end]) {
				end--;
			} else {
				if (seen[start]) {
					maxSum = Math.max(maxSum, start + end);
				}
				start++;
			}
		}

		return maxSum;
	}

	// Counting Sort
	// We can leverage the constraint info that the input number range is limited to
	// [1..1000] and use a counting sort. Then, we can use the 2 pointers pattern to
	// enumerate pairs in the [1..1000] range.
	// Note: The result can be sum of 2 identical numbers, and that means lo can be
	// equal to hi. In this case, we need to check if count for that number is > 1.
	// Optimizations:
	// * hi can be set to either max number (1000) or k-1 (size-1), whichever is
	// smaller.
	// * We can ignore numbers > k - 1.
	// * We can use a boolean array (seen) instead of count. In the 1st loop, we
	// will check if i is a duplicate (seen[i] already true) and set answer to the
	// highest i + i < k. Note that the 2 pointers loop will run while lo < hi, not
	// while lo <= hi.
	// * We can break the 2 pointers loop as soon as nums[lo] or lo > k / 2.
	// Time complexity - O(n+m), where m is the range of values in input arrach
	// Space complexity - O(m) to count each value.
	private static int twoSumLessThanKCountingSortInt(int[] nums, int k) {
		int size = Math.min(1001, k);
		int[] count = new int[size];

		for (int num : nums) {
			if (num < k) {
				count[num]++;
			}
		}

		int maxSum = -1;

		int start = 1;
		int end = size - 1; // 1000

		while (start <= end) {
			if (start > k / 2) {
				break;
			}
			if (start + end >= k || count[end] == 0) {
				end--;
			} else {
				if (count[start] > (start == end ? 1 : 0)) {
					maxSum = Math.max(maxSum, start + end);
				}
				start++;
			}
		}

		return maxSum;
	}

	// 2 Pointers
	// The sum of 2 values can be any value smaller than the target, so we can't use
	// a HashMap. We do not know which value to lookup, so we need to sort the array
	// and use a 2 pointers or a binary search pattern. In a sorted array, it's easy
	// to find elements that are close to a given value.
	// We first sort the array. We use 2 pointers set to the first and last element
	// respectively. We compare the sum of these 2 elements with the target. If the
	// sum is < target, we update the maxSum and increment the lower pointer left.
	// Otherwise, we decrement the higher pointer right. Thus, the sum always moves
	// toward the target, and we remove/prune pairs that would move it further away.
	// This works only if the array is sorted. Since, the sum must be < target, we
	// don't stop when we find the pair that sums exactly as the target. We
	// decrement the higher pointer and continue until the pointers collide. For
	// each iteration we track the max sum - if it's smaller than the target.
	// Optimization: We break from the 2 pointer loop, as soon as nums[left] > k/2.
	// In the sorted array, nums[left] is the smallest of the remaining elements, so
	// nums[right] > k/2 for any right. So nums[left] + nums[right] >= k for the
	// remaining elements.
	// Time complexity - O(nlogn) to sort the array and the 2 pointers approach
	// takes O(n). Hence, the time taken can be linear for sorted array.
	// Space complexity - O(logn) for sorting algorithm via Arrays.sort(nums).
	public static int twoSumLessThanK2Pointers(int[] nums, int k) {
		int n = nums.length;
		Arrays.sort(nums);

		if (nums[0] >= k) {
			return -1;
		}

		int start = 0;
		int end = n - 1;

		int maxSum = -1;

		while (start < end) {
			if (nums[start] > k / 2) {
				break;
			}
			int sum = nums[start] + nums[end];
			if (sum < k) {
				maxSum = Math.max(maxSum, sum);
				start++;
			} else {
				end--;
			}
		}
		return maxSum;
	}

	// Binary Search
	// We first sort the nums array. Then, instead of moving 2 pointers towards the
	// target, we iterate through each element nums[i], and binary search for a
	// complement value k - nums[i]. This approach is less efficient than 2
	// pointers, however, it can be more intuitive to come up.
	// The binary search returns the "insertion point" for the searched value, i.e.
	// the position where that value would be inserted to keep the array sorted. So,
	// the binary search points to the 1st element that is >= the complement value.
	// Since our sum < k, we consider the element immediately before the found
	// element.
	// In Java, if there are multiple elements that match the search value, the
	// Arrays.binarySearch function doesn't guarantee to point to the 1st one.
	// That's why in the Java solution we search for k - nums[i] - 1. We decrement
	// the pointer only if the value we found is > k - nums[i] - 1.
	// Time complexity - O(nlogn) to sort the array and do binary search for each
	// element.
	// Space complexity - O(logn) for sorting algorithm via Arrays.sort(nums).
	private static int twoSumLessThanKBinarySearch(int[] nums, int k) {
		int n = nums.length;
		Arrays.sort(nums);

		if (nums[0] >= k) {
			return -1;
		}

		int maxSum = -1;

		for (int i = 0; i < n; i++) {
			int start = i + 1;
			int end = n - 1;
			int key = k - nums[i] - 1;

			while (start <= end) {
				int mid = start + ((end - start) >> 1);

				if (nums[mid] < key) {
					start = mid + 1;
				} else {
					end = mid - 1;
				}
			}

			// We can decrement start when nums[start] > key as start will point to 1st
			// value > key due to lower bound binary search
			if (start == n || nums[start] > key) {
				start--;
			}

			if (start > i) {
				maxSum = Math.max(maxSum, nums[i] + nums[start]);
			}
		}
		return maxSum;
	}
}
