package LeetCode.Arrays;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 * P1200. Minimum Absolute Difference - Easy
 * 
 * Given an array of distinct integers arr, find all pairs of elements 
 * with the minimum absolute difference of any two elements.
 * 
 * Return a list of pairs in ascending order(with respect to pairs), each pair [a, b] follows
 * > a, b are from arr
 * > a < b
 * > b - a equals to the minimum absolute difference of any two elements in arr
 * 
 * Constraints:
 * > 2 <= arr.length <= 10^5
 * > -10^6 <= arr[i] <= 10^6
 * 
 * Approach - Sorting, List clear, Counting sort
 */
public class P1200MinimumAbsoluteDifference {

	public static void main(String[] args) {
//		int[] arr = { 4, 2, 1, 3 };
//		int[] arr = { 1, 3, 6, 10, 15 };
		int[] arr = { 3, 8, -10, 23, 19, -4, -14, 27 };

		List<List<Integer>> minDiffListSortOneTraversal = minimumAbsDifferenceSortOneTraversal(arr);
		System.out.println("Sort One Traversal: The pairs of elements with minimum absolute difference is: "
				+ minDiffListSortOneTraversal);

		List<List<Integer>> minDiffListCountSort = minimumAbsDifferenceCountSort(arr);
		System.out.println(
				"CountSort: The pairs of elements with minimum absolute difference is: " + minDiffListCountSort);
	}

	// Sort + 1 Traversal
	// iteration where we found minDiff to use later in 2nd iteration by updating
	// the minDiff and the answer list in 1 iteration. We sort the original array so
	// that we don't need to use nested loops to find the min difference. The pair
	// of number having the min difference are adjacent so we simply iterate the
	// array to find this difference.
	// Time complexity - O(nlong), for sorting the array (max time taken).
	// Space complexity - O(n), we sort the arr in place via Arrays.sort() which
	// is implemented using a variant of the Quick Sort algorithm which takes
	// O(logn) space. Also, we use the output list - minDiffList, which itself
	// doesn't count towards the space complexity, the space used by the answer
	// array that is not part of the output is counted. For example - for array
	// [1,3,5,7,8], at some point, the answer array will contain n - 2 pairs, each
	// with a difference of 2, but the output will consist of 1 pair with a
	// difference of 1. Thus, the answer array requires O(n) space.
	public static List<List<Integer>> minimumAbsDifferenceSortOneTraversal(int[] arr) {
		int n = arr.length;
		Arrays.sort(arr);

		List<List<Integer>> minDiffList = new ArrayList<>();

		int minDiff = Integer.MAX_VALUE;

		for (int i = 1; i < n; i++) {
			int diff = Math.abs(arr[i] - arr[i - 1]);

			if (diff == minDiff) {
				minDiffList.add(Arrays.asList(arr[i - 1], arr[i]));
			} else if (diff < minDiff) {
				minDiff = diff;

				minDiffList.clear();
				minDiffList.add(Arrays.asList(arr[i - 1], arr[i]));
			}

		}

		return minDiffList;
	}

	// Counting sort
	// The sorting takes nlogn time, whcih is the dominant term in time complexity.
	// As per constraints the array has distinct integers and the range of value for
	// arr[i] is -10^6 <= arr[i] <= 10^6. We can use counting sort, which take O(m)
	// time where m = length of the count array = 10^6-(-10^6) + 1 (covers all
	// possible values within the given constraint), or 1 + the difference between
	// max and min value present in the array. Counting sort is not comparision sort
	// and thus O(nlong) time compelexity of comparision sorting doesn't apply.
	// To perform counting sort, we create an empty array: line, and for each number
	// in arr, we increment line[index] where the index is based on the number's
	// value. The size is 2*10^6 + 1 or lesser (max - min + 1). The index of the
	// auxiliary array is from 0 to 2*10^6, while the range is from -10^6 to 10^6.
	// So we need to build a bijection, a 1-to-1 correspondence between the element
	// value and the index of the auxiliary array. We can map the value to index
	// where this element should be placed by adding a term shift = -10^6 to the
	// value. Hence, for each value in arr, we'll set line[value+shift] = 1.
	// To save space we'll map the smallest value in arr to position 0 in line, this
	// means that shift should equal = -arr.min.
	// How do we sort the array? We iterate over the array, and for each integer
	// element (value), we find the corresponding index of this integer using index
	// = value + shift and increase the value at index in the auxiliary array
	// line by 1 or line[index] += 1.
	// Once we've iterated over every element in arr, every index in line that
	// corresponds to a value in arr will have changed from 0 to 1. The last step is
	// to traverse the modified line once, starting from the 1st index. Each index
	// in line, where line[index] is not 0, signifies the value: index - shift
	// exists in arr. Thus by traversing line from left to right, we can collect the
	// values in sorted order.
	// Hot to collect and compare pairs of adjacent numbers?
	// This is similar to the sorting + 1 traversal approach, where we
	// simultaneously update the answer list and the minimum difference. We iterate
	// over the modified line array, and for each index i, we check if line[i] = 0
	// or 1. If it's = 0, it means no element of value curr = i - shift is there in
	// array, so we move to next index. If line[i] = 1, it means that there is an
	// element of value curr = i - shift in the input array and that this element
	// composes a pair with the previous element. We have pair {prev, curr}, and we
	// check if the absolute difference of this pair currentPairDiff is <, = or >
	// than the minimum absolute difference minPairDiff. If it >, then we move on to
	// next pair but updating prev = curr and moving to next index of line. If it's
	// =, we add this pair to the answer list, assign prev = curr, and move to the
	// next index. If it's <, we discard all the pairs in the answer list since
	// their absolute difference is > min absolute difference just found. We addid
	// this pair to the list, assign prev= curr and also minPairDiff = currPairDiff.
	// Tip: If the problem constraints are provided, it's good idea to consider the
	// constraints when deciding the approach. Example - sorting takes O(nlong)
	// time, in worst case n = 10^5, where n = length of arr. The counting sort
	// approach takes O(m+n) time, in worst case m = 2*10^6, where m = difference
	// between min and max element in array. In this case, the previous and current
	// approaches have similar worst-case run times, so both approaches are
	// acceptable. However, if the constraints were difference and m was much larger
	// than nlogn, then previous approach would be the better option and vice versa.
	// Time complexity - O(m + n)
	// Space complexity - O(m + n), for auxiliary array of size m. While the output
	// array doesn't count towards the space complexity, the answer array is
	// modified in the same manner as in previous approach, as the answer array is
	// not guaranteed to only contain the output values. In the worst case, the
	// answer array will temporarily contain n - 2 values that are not part of the
	// output array. Hence, the answer array will use O(n) space.
	private static List<List<Integer>> minimumAbsDifferenceCountSort(int[] arr) {
		int max = arr[0];
		int min = arr[0];

		for (int num : arr) {
			if (num > max) {
				max = num;
			}
			if (num < min) {
				min = num;
			}
		}

		int countLen = max - min + 1;
		int[] count = new int[countLen];

		int shift = -min;

		// For each integer num in array, we increment line[num+shift] by 1.
		for (int num : arr) {
			count[num + shift]++;
		}

		int prev = min;

		int minDiff = Integer.MAX_VALUE;

		List<List<Integer>> minDiffList = new ArrayList<>();

		// Iterate over the array count and check if count[i] holds the occurence of an
		// input integer.
		for (int i = 1; i < countLen; i++) {
			if (count[i] == 1) {
				int curr = i - shift;
				int currDiff = curr - prev;

				if (minDiff == currDiff) {
					minDiffList.add(Arrays.asList(prev, curr));
				} else if (minDiff > currDiff) {
					minDiffList.clear();
					minDiffList.add(Arrays.asList(prev, curr));
					minDiff = currDiff;
				}

				prev = curr;
			}
		}

		return minDiffList;
	}

}
