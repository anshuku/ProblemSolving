package LeetCode.BinarySearch;

/*
 * P702. Search in a Sorted Array of Unknown Size - Medium
 * 
 * This is an interactive problem.
 * 
 * You have a sorted array of unique elements and an unknown size. You do not have an access to the 
 * array but you can use the ArrayReader interface to access it. You can call ArrayReader.get(i) that:
 * 
 * > returns the value at the ith index (0-indexed) of the secret array (i.e., secret[i]), or
 * > returns 2^31 - 1 if the i is out of the boundary of the array.
 * 
 * You are also given an integer target.
 * 
 * Return the index k of the hidden array where secret[k] == target or return -1 otherwise.
 * 
 * You must write an algorithm with O(log n) runtime complexity.
 * 
 * Constraints:
 * > 1 <= secret.length <= 10^4
 * > -10^4 <= secret[i], target <= 10^4
 * > secret is sorted in a strictly increasing order.
 * 
 * Approach - Binary Search, Bit Manipulation
 */
public class P702SearchInSortedArrayOfUnknownSize {

	private static final int MAX = Integer.MAX_VALUE;

	// This is ArrayReader's API interface.
	// You should not implement it, or speculate about its implementation
	// interface ArrayReader {
	// public int get(int index) {}
	// }
	static class ArrayReader {
		int[] arr;

		ArrayReader(int[] arr) {
			this.arr = arr;
		}

		public int get(int index) {
			return arr[index];
		}

	}

	public static void main(String[] args) {
		ArrayReader reader = new ArrayReader(
				new int[] { -1, 0, 3, 5, 9, 12, MAX, MAX, MAX, MAX, MAX, MAX, MAX, MAX, MAX, MAX, MAX });
//		int target = 9;
		int target = 12;

		int getIndexDefineBoundary = searchDefineBoundary(reader, target);
		System.out.println("Define Boundary: The index of the given target is: " + getIndexDefineBoundary);

		int getIndexConstraints = searchConstraints(reader, target);
		System.out.println("Constraints: The index of the given target is: " + getIndexConstraints);

		int getIndexConstraintsLastValid = searchConstraintsLastValid(reader, target);
		System.out.println("Constraints Last Valid: The index of the given target is: " + getIndexConstraintsLastValid);
	}

	// Binary Search: Define search limits
	// Split into two subproblems:
	// The array is sorted so one could try to fit into a logarithmic time
	// complexity. It means 2 subproblems and both should be done in a logarithmic
	// time:
	// > Define search limits, i.e. left and right boundaries for the search.
	// > Perform a binary search in the defined boundaries.
	// Define Search boundaries
	// We take 1st two indices, 0 and 1, as left and right boundaries. If the target
	// value is not among these zeroth and the 1st element, then it's outside the
	// boundaries, on the right. We move the left boundary to the right, and the
	// right boundary needs to be extended. To keep logarithmic time complexity, we
	// extend it twice as far: right = right * 2. If the target now is less than the
	// right element, we're done, the boundaries are set. If not, repeat these 2
	// steps till the boundaries are established:
	// > Move the left boundary to the right: left = right.
	// > Extend the right boundary: right = right*2.
	// This makes the target between left and right boundaries.
	// Prerequisites: left and right shifts (biwise shifts) to speed up:
	// Left shift: x << 1, or multiplying by 2: x*2.
	// Right shift: x >> 1, or dividing by 2: x/2.
	// We then use binary search, sped up via the bitwise right shifts, to find the
	// target element in the given range left and right.
	// We also use the bitwise left shift in defining search limits as right <<= 1,
	// in place of right *= 2.
	// Time complexity - O(logT), where T is an index of target value. There are 2
	// operations here: to define search boundaries and to perform binary search.
	// We find the number of steps k to set up the boundaries. In the 1st step, the
	// boundaries are 2^0...2^(0+1), on the 2nd step 2^1...2^(1+1), etc. When
	// everything is done, the boundaries are 2^k..2^(k+1) and 2^k < T <= 2^(k+1).
	// That means one needs k = logT steps to setup the boundaries, which means
	// O(logT) time complexity.
	// For time complexity of the binary search. There are 2^(k+1) - 2^k = 2^k
	// elements in the boundaries, i.e. 2^logT = T elements. Now binary search has
	// logarithmic time complexity, so O(logT) time.
	// Space complexity - O(1)
	public static int searchDefineBoundary(ArrayReader reader, int target) {
		// Search boundaries
		int start = 0;
		int end = 1;

		while (reader.get(end) < target) {
			start = end;
			end <<= 1;
		}

		// Binary search
		while (start <= end) {
			int mid = start + ((end - start) >> 1);

			if (reader.get(mid) == target) {
				return mid;
			} else if (reader.get(mid) < target) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}

		// There is no target element
		return -1;
	}

	private static int searchConstraints(ArrayReader reader, int target) {
		int start = 0;
		int end = 10; // 10000, the max number of elements possible as per constraints

		while (start <= end) {
			int mid = start + (end - start) / 2;

			if (reader.get(mid) == target) {
				return mid;
			} else if (reader.get(mid) < target) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}

		return -1;
	}

	private static int searchConstraintsLastValid(ArrayReader reader, int target) {
		int start = 0;
		int end = 10; // 10000

		int key = MAX;

		// We find the last valid index of the ArrayReader with lower bound binary
		// search for key as MAX. We have start index at end which is the 1st index
		// where MAX starts, so we take (start - 1) as the end index for our binary
		// search on reader's secret array.
		while (start <= end) {
			int mid = start + ((end - start) >> 1);

			if (reader.get(mid) < key) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}

		end = start - 1; // Assign the value of start to end first before reinitializing start to 0.
		start = 0;

		while (start <= end) {
			int mid = start + ((end - start) >> 1);

			if (reader.get(mid) == target) {
				return mid;
			} else if (reader.get(mid) < target) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}
		return -1;
	}
}
