package LeetCode.BinarySearch;

import java.util.Arrays;

/*
 * P34. Find First and Last Position of Element in Sorted Array - Medium
 * 
 * Given an array of integers nums sorted in non-decreasing order, 
 * find the starting and ending position of a given target value.
 * 
 * If target is not found in the array, return [-1, -1].
 * 
 * You must write an algorithm with O(log n) runtime complexity.
 * 
 * Approach - Binary Search lower and upper bound
 */
public class P34FindFirstLastPositionElementSortedArray {

	public static void main(String[] args) {
		int[] nums = { 5, 7, 7, 8, 8, 10 };
		int target = 8;
//		int target = 6;

//		int[] nums = {};
//		int target = 0;

//		int[] nums = {1};
//		int target = 1;

		int[] rangeTwoScans = searchRangeTwoScans(nums, target);
		System.out.println("Two Scans: The start and ending position of the given target value: "
				+ Arrays.toString(rangeTwoScans));

		int[] rangeTwoScansAlt = searchRangeTwoScansAlt(nums, target);
		System.out.println("Two Scans Alternate: The start and ending position of the given target value: "
				+ Arrays.toString(rangeTwoScansAlt));

		int[] rangeTwoScansMid = searchRangeTwoScansMid(nums, target);
		System.out.println("Two Scans Mid: The start and ending position of the given target value: "
				+ Arrays.toString(rangeTwoScansMid));
	}

	// 2 scans
	// First we check the edge cases where the number of elements = 0, or target <
	// 1st element of nums or target > last element of nums, we return {-1,-1}.
	// We find the lower bound via lower bound binary search, if the element at
	// start pointer != target, it means there is no target, so we return {-1,-1}.
	// Otherwise, we store the result of the 1st index which matches target in a
	// variable begin. We then scan the remaing half from that start element till
	// the end via upper bound binary search, at the end, index start will hold the
	// element which is just greater than target (can reach index = n), we subtract
	// - 1, as it will hold the last element which equals target, we return
	// {begin,start-1} at the end.
	private static int[] searchRangeTwoScans(int[] nums, int target) {
		int n = nums.length;

		if (n == 0 || target < nums[0] || target > nums[n - 1]) {
			return new int[] { -1, -1 };
		}

		int start = 0;
		int end = n - 1;

		while (start <= end) {
			int mid = start + ((end - start) >> 1);

			if (nums[mid] < target) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}

		if (start == n || nums[start] != target) { // start == n ||, not needed as we already have target > nums[n - 1]
			return new int[] { -1, -1 };
		}

		int begin = start;
		end = n - 1;

		while (start <= end) {
			int mid = start + ((end - start) >> 1);

			if (nums[mid] <= target) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}

		return new int[] { begin, start - 1 };
	}

	public static int[] searchRangeTwoScansAlt(int[] nums, int target) {
		int n = nums.length;
		int start = 0;
		int end = n - 1;
		int lowerBound = 0;
		int upperBound = 0;

		while (start <= end) {
			int mid = start + (end - start) / 2;
			if (nums[mid] <= target) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}
		if (start != 0 && nums[start - 1] == target) {
			upperBound = start - 1;
		} else {
			return new int[] { -1, -1 };
		}

		start = 0;
		end = nums.length - 1;

		while (start <= end) {
			int mid = start + (end - start) / 2;
			if (nums[mid] < target) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}
		lowerBound = start;
		// below is not needed as we already have a condition in upper bound
		// reverse is also true when lower bound is found first and then upper bound
		// we don't need below(similar for upper bound) condition
//		if (start != n && nums[start] == target) {
//			lowerBound = start;
//		} else {
//			return new int[] { -1, -1 };
//		}

		return new int[] { lowerBound, upperBound };
	}

	// 2 Binary searches
	// We use 2 binary searches to find the 1st and last position of the target. We
	// can make a small tweak to the checks we perform on the middle element. This
	// tweak will help one determine the 1st and the last position of an element. We
	// compare nums[mid] == target, which checks if we found the target or not. But,
	// for this case, we also need to check if mid is the first or the last index
	// where the target occurs.
	// For First position in the array: There are 2 situations where an index will
	// be the 1st occurrence of the target in the array:
	// 1. If mid element is the same as begin or mid == start, which implies our mid
	// element is the 1st element in the remaining subarray.
	// 2. The element to the left of this mid index is not equal to the target we're
	// searching for, i.e. nums[mid - 1] != target.
	// If this condition is not met, we continue to search on the left side of the
	// array for the 1st occurrence of the target.
	// For Last position in the array: There are 2 situations where an index will be
	// the last occurrence of the target in the array:
	// 1. If mid element is the same as end or nums[mid] == end, which implies our
	// mid element is the last element in the remaing subarry.
	// 2. The element to the right of mid is not equal to the target we're searching
	// for, i.e. nums[mid + 1] != target.
	// If this condition is not met, we continue to search on the right side of the
	// array for the last occurrence of the target.
	// Time complexity - O(nlogn), each time we're discarding half of the array we
	// are scanning and we're done after a logarithmic number of steps. We perform
	// binary search twice in this case.
	// Space complexity - O(1)
	private static int[] searchRangeTwoScansMid(int[] nums, int target) {
		int lowerBound = getBounds(nums, target, true);
		if (lowerBound == -1) {
			return new int[] { -1, -1 };
		}
		int upperBound = getBounds(nums, target, false);
		return new int[] { lowerBound, upperBound };
	}

	private static int getBounds(int[] nums, int target, boolean isFirst) {
		int start = 0;
		int end = nums.length - 1;

		while (start <= end) {
			int mid = start + (end - start) / 2;

			if (nums[mid] == target) {
				// For lower bound search
				if (isFirst) {
					// We've found our lower bound.
					if (mid == start || nums[mid - 1] != target) {
						return mid;
					} else { // We search on the left side for the bound.
						end = mid - 1;
					}
				} else { // For upper bound search
					// We've found our upper bound.
					if (mid == end || nums[mid + 1] != target) {
						return mid;
					} else { // We search on the right side for the bound.
						start = mid + 1;
					}
				}
			} else if (nums[mid] < target) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}
		return -1;
	}
}
