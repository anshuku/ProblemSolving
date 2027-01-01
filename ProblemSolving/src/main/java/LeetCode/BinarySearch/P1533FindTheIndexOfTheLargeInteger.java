package LeetCode.BinarySearch;

/*
 * P1533. Find the Index of the Large Integer - Medium
 * 
 * We have an integer array arr, where all the integers in arr are equal except for one integer 
 * which is larger than the rest of the integers. You will not be given direct access to 
 * the array, instead, you will have an API ArrayReader which have the following functions:
 * 
 * > int compareSub(int l, int r, int x, int y): where 0 <= l, r, x, y < ArrayReader.length(), l <= r and x <= y. 
 * The function compares the sum of sub-array arr[l..r] with the sum of the sub-array arr[x..y] and returns:
 * >> 1 if arr[l]+arr[l+1]+...+arr[r] > arr[x]+arr[x+1]+...+arr[y].
 * >> 0 if arr[l]+arr[l+1]+...+arr[r] == arr[x]+arr[x+1]+...+arr[y].
 * >> -1 if arr[l]+arr[l+1]+...+arr[r] < arr[x]+arr[x+1]+...+arr[y].
 * 
 * > int length(): Returns the size of the array.
 * 
 * You are allowed to call compareSub() 20 times at most. You can assume both functions work in O(1) time.
 * 
 * Return the index of the array arr which has the largest integer.
 * 
 * Constraints:
 * > 2 <= arr.length <= 5 * 10^5
 * > 1 <= arr[i] <= 100
 * > All elements of arr are equal except for one element which is larger than all other elements.
 * 
 * Approach - Binary Search, Ternary Search
 * 
 * Follow up:
 * > What if there are two numbers in arr that are bigger than all other numbers?
 * > What if there is one number that is bigger than other numbers and one number that is smaller than other numbers?
 */
public class P1533FindTheIndexOfTheLargeInteger {

	static class ArrayReader {
		private int[] arr;

		ArrayReader(int[] arr) {
			this.arr = arr;
		}

		int compareSub(int l, int r, int x, int y) {
			int sum1 = 0;
			for (int i = l; i <= r; i++) {
				sum1 += arr[i];
			}

			int sum2 = 0;
			for (int i = x; i <= y; i++) {
				sum2 += arr[i];
			}

			return Integer.compare(sum1, sum2);
		}

		int length() {
			return arr.length;
		}
	}

	public static void main(String[] args) {
//		int[] arr = { 7, 7, 7, 7, 10, 7, 7, 7 };
//		int[] arr = { 6, 6, 12 };
//		int[] arr = { 6, 12 };
//		int[] arr = { 12, 6 };
		int[] arr = { 1, 2, 1, 1, 1, 1, 1, 1, 1 };

		ArrayReader reader = new ArrayReader(arr);

		int largestIndexMidLeftRight = getIndexMidLeftRight(reader);
		System.out.println(
				"Mid Left Right: The index of the array having largest integer is: " + largestIndexMidLeftRight);

		int largestIndexMidOneThird = getIndexMidOneThird(reader);
		System.out
				.println("Mid One Third: The index of the array having largest integer is: " + largestIndexMidOneThird);

		int largestIndexMidSeparateFull = getIndexMidSeparateFull(reader);
		System.out.println(
				"Mid Separate Full: The index of the array having largest integer is: " + largestIndexMidSeparateFull);

		int largestIndexMidSeparateBit = getIndexMidSeparateBit(reader);
		System.out.println(
				"Mid Separate Bit: The index of the array having largest integer is: " + largestIndexMidSeparateBit);

	}

	public static int getIndexMidLeftRight(ArrayReader reader) {
		int n = reader.length();

		int start = 0;
		int end = n - 1;

		while (start < end) {
			int mid1 = start + ((end - start) >> 1);
			int mid2 = (start + end + 1) / 2;

			if (reader.compareSub(start, mid1, mid2, end) < 0) {
				start = mid2;
			} else {
				end = mid1;
			}

		}
		return start;
	}

	// Ternary search
	// Each time we divide the interval into 3 thirds. Compare 2 of them. If one is
	// heavier, we'll search in it. If they are equal, we'll search in the rest
	// third. The idea is Balance Puzzle
	// (https://en.wikipedia.org/wiki/Balance_puzzle)
	// In each iteration, we only need the left subarray and the right subarray to
	// be of equal length. Thus, setting the length of each to be
	// Math.ceil(length/3) will roughly eliminate roughly two thirds of the
	// remaining array in each iteration and hence make it faster.
	// Time complexity - O(log 3 n)
	// Space complexity - O(1)
	private static int getIndexMidOneThird(ArrayReader reader) {
		int start = 0;
		int end = reader.length() - 1;

		while (start < end) {
			int oneThird = (int) Math.floor((end - start) / 3); // Math.ceil() also works

			int sign = reader.compareSub(start, start + oneThird, end - oneThird, end);

			if (sign == 0) {
				start = start + oneThird + 1;
				end = end - oneThird - 1;
			} else if (sign > 0) {
				end = start + oneThird;
			} else {
				start = end - oneThird;
			}
		}
		return start;
	}

	// Binary Search
	// We want to eliminate the duplicated values and find the larger number. We
	// cannot get each element but the given API allows us to compare the sum of all
	// elements in 2 subarrays. If the array is broken into 2 equally sized halves
	// and all the elements in the array were equal, the sum of the two halves would
	// also have an equal sum, but if 1 element is larger in either of the halves
	// then that respective half will have a larger sum. Then we could discard the
	// other half because it doesn't hold the answer, and continue searching on the
	// remaining array.
	// It will work great if there are an even number of elements in the array, but
	// if the array has odd elements then if we break it into 2 parts then one part
	// will have more elements, thus we can't guarantee where the large element in
	// after comparing their sum. Instead, we can keep one element separate at the
	// end (we can keep it at mid as well), then the remaining arrays will become
	// even.
	// If the current search space has an odd length, we can break the array into 3
	// parts - left, right and one separate element - extraElement. Now there are 3
	// possibilities:
	// > The sum of all the elements in left is larger than the > sum of all the
	// elements in right. The larger element is in the left part, we can eliminate
	// all elements in right and that extraElement.
	// > The sum of all the elements in left is smaller than the < sum of all the
	// elements in right. The larger element is in the right part, we can eliminate
	// all elements in left and that extraElement.
	// The sum of all the elements in left equals = the sum of all the elements in
	// right. The larger element is not in either, we can eliminate all elements in
	// both parts. The larger element is the extraElement. We return immediately.
	// This case is only for odd size of search space.
	// Hence, with each comparision, we are eliminating at least half of the number
	// of elements of the search space. Thus, we use a modified binary search.
	// Example - Suppose the array has 26 elements. All its elements are 1, except
	// one is 2. arr = [1,1,1,1,1,1,1,1,2,1,1,1,1,|1,1,1,1,1,1,1,1,1,1,1,1,1]
	// [1,1,1,1,1,1,1,1,2,1,1,1,1,|1,1,1,1,1,1,1,1,1,1,1,1,1]
	// [1,1,1,1,1,1,|1,1,2,1,1,1,1] <- left part of above
	// [1,1,2,|1,1,1] <- right
	// [1,|1,2] <- left
	// Gives 2 as the extra element.
	// > At the very beginning, the sum of all the elements in the left subarray (in
	// yellow) is larger than > the sum of all the elements in the right subarray
	// (in green). We eliminate the right subarray.
	// > Now, the sum of all the elements in the left subarray (in yellow) is
	// smaller than the < sum of all the elements in the right subarray (in green).
	// We eliminate the left subarray and the leftover element (in cyan) since the
	// toal number of elements is odd (13).
	// > Checking again, the sum of all the elements in the left subarray (in
	// yellow) is larger than the sum of all the elements in the right subarray (in
	// green). We eliminate the left subarray (total size = 6).
	// > Finally, the sum of all the elements in the left subarray (in yellow)
	// equals = to the sum of all the elements in the right subarray (in green). We
	// eliminate both and the leftover element (in cyan) is the answer.
	// We use start as the leftmost index and length as the size of the search
	// space. The larger interger's index is always in [start, start + length].
	// Time complexity - O(logN), after every check we reduce our array size by
	// half, thus we will make at most logN calls to the API, where each API call
	// takes constant time.
	// Space complexity - O(1)
	private static int getIndexMidSeparateFull(ArrayReader reader) {
		// start is the leftmost index of the search space which is only updated
		// throughout by moving right or remaining at the same place. start+=length
		int start = 0;
		// length is the size of the search space
		int length = reader.length();

		while (length > 1) {
			length >>= 1;

			// The left subarray starts from index left and right part starts from left +
			// length, both subarrays have length elements.
			int compare = reader.compareSub(start, start + length - 1, start + length, start + length + length - 1);

			// If compare is 0, we return left + length + length or the end index of current
			// search, as the leftover element is the larger integer. Note that this is only
			// possible if the current search space has an odd length, so if we have an even
			// length we don't get compare = 0.
			if (compare == 0) {
				return start + length + length; // extra element is the larger integer
			} else if (compare < 0) { // If compare is -1, increase left by length;
				start += length;
			}
			// If compare is 1, we don't need to do anything because left bound stays the
			// same and we already divided length by 2.
		}
		// At end, if search ends without returing, the left bound is the answer.
		return start;
	}

	private static int getIndexMidSeparateBit(ArrayReader reader) {
		int n = reader.length();
		int start = 0;
		int end = n - 1;

		while (start < end) {
			int mid = start + ((end - start) >> 1);
			int size = end - start + 1;

			int startMid = mid - (size & 1);

			int compare = reader.compareSub(start, startMid, mid + 1, end);

			if (compare == 0) {
				return mid;
			} else if (compare < 0) {
				start = mid + 1;
			} else {
				end = startMid;
			}
		}
		return start;
	}

}
