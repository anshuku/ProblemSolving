package LeetCode.Intervals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/*
 * 352. Data Stream as Disjoint Intervals - Hard
 * 
 * Given a data stream input of non-negative integers a1, a2, ..., an, 
 * summarize the numbers seen so far as a list of disjoint intervals.
 * 
 * Implement the SummaryRanges class:
 * > SummaryRanges() Initializes the object with an empty stream.
 * > void addNum(int value) Adds the integer value to the stream.
 * int[][] getIntervals() Returns a summary of the integers in the stream currently 
 * as a list of disjoint intervals [starti, endi]. The answer should be sorted by starti.
 * 
 * Constraints:
 * > 0 <= value <= 10^4
 * > At most 3 * 10^4 calls will be made to addNum and getIntervals.
 * > At most 10^2 calls will be made to getIntervals.
 * 
 * Follow up: What if there are lots of merges and the number of 
 * disjoint intervals is small compared to the size of the data stream?
 * 
 * Your SummaryRanges object will be instantiated and called as such:
 * SummaryRanges obj = new SummaryRanges();
 * obj.addNum(value);
 * int[][] param_2 = obj.getIntervals();
 * 
 * Approach - Intervals: Binary Search, TreeSet, TreeMap
 */
public class P352DataStreamAsDisjointIntervals {

	// We maintain the values in a sorted list for that we use lower bound binary
	// search to find the insertion point of the value in the list.
	static class SummaryRangesBinarySearch {

		List<Integer> list;

		public SummaryRangesBinarySearch() {
			list = new ArrayList<>();
		}

		// We use list.add(index, value) to insert the value at the required index. We
		// prevent duplicate values from being inserted into the list by checking if the
		// list contains the same value at the calculated index via binary search.
		public void addNum(int value) {
			// To make the algo efficient we can precheck the list size and last entry so
			// that we can insert the value directly if the list is empty or the last value
			// of the list is < value.
			if (list.isEmpty() || list.getLast() < value) {
				list.add(value);
				return; // Return here as the method return void
			}

			int start = 0;
			int end = list.size() - 1;

			while (start <= end) {
				int mid = start + ((end - start) >> 1);

				if (list.get(mid) < value) {
					start = mid + 1;
				} else {
					end = mid - 1;
				}
			}

			// To prevent duplicates which will break the algorithm while fetching
			// intervals.
			if (list.get(start) == value) {
				return;
			}

			// list.add() inserts the value at the required index and shift the element
			// present in the required index till the end of the list by 1.
			list.add(start, value);
		}

		// We use intervals property to form the required interval 2D array. We check if
		// we can append the current value to last interval present in the intervals
		// list. If the difference bettween current value and last intervals end value
		// is 1, we update the last intervals end value to current value. Otherwise, we
		// add the interval [num, num];
		public int[][] getIntervals() {
			int n = list.size();
			if (n == 0) {
				return new int[0][0];
			}

			List<int[]> intervals = new ArrayList<>();

			for (int num : list) {
				if (!intervals.isEmpty() && num - intervals.getLast()[1] == 1) {
					intervals.getLast()[1] = num;
				} else {
					intervals.add(new int[] { num, num });
				}
			}

//			int[][] result = new int[intervals.size()][2];
//			int idx = 0;
//			for (int[] interval : intervals) {
//				result[idx++] = interval;
//			}
//			return result;
			return intervals.toArray(new int[0][]);
		}
	}

	// Saving values to an ordered set: TreeSet
	// As per question, we need to combine consecutive values into intervals, viz -
	// if we've value of 1, 2, 3 and 4, we can make an interval that starts from 1
	// and ends at 4 or [1, 4]. If the data is sorted, we can easily iterate over it
	// to find the intervals. We need a data structure that inserts elements while
	// maintaining sorted order, otherwise we would need to sort the data every time
	// we call getIntervals, which is expensive.
	// TreeSet in Java helps, as we can iterate on the values in the increasing
	// order and elements can be added in O(logn). To find the intervals, we can
	// look at each value and check if it's adjacent to the previous one. If it is
	// (difference is 1), we can build an interval, else we need to start a new one.
	// Time complexity - O(logn) for addNum, O(n) for getIntervals.
	// For addNum, we insert a value into the TreeSet which takes O(logn) time.
	// For getIntervals, we iterate all the values in the TreeSet which is the same
	// as travesing the whole tree.
	// Space complexity - O(n)
	static class SummaryRangesTreeSet {

		TreeSet<Integer> set;

		public SummaryRangesTreeSet() {
			set = new TreeSet<>();
		}

		public void addNum(int value) {
			// Set helps prevent duplicates which may fail the algorithm.
			set.add(value);
		}

		public int[][] getIntervals() {
			// If the set is empty, return an empty array else [-1,-1,] will be used.
			if (set.isEmpty()) {
				return new int[0][0];
			}

			List<int[]> intervals = new ArrayList<>();

			// We initialize left and right as the left bound and right bound of the current
			// interval.
			int left = -1, right = -1;

			for (int value : set) {
				if (left < 0) { // for 1st value
					left = right = value;
				} else if (right == value - 1) { // for adjacency, updation of interval right bound
					right = value; // We can continue the current interval
				} else {
					// We can't continue the current interval so we add [left, right]
					intervals.add(new int[] { left, right });
					left = right = value; // start a new interval
				}
			}
			// There is a leftover interval at the end which we started at the end, the
			// extension case.
			intervals.add(new int[] { left, right });
			return intervals.toArray(new int[0][]);
		}
	}

	// Maintain all the intervals in an ordered map: TreeMap
	// This is the answer to the follow up.
	// Instead of storing the values and then building the intervals every time we
	// call getIntervals, we can just store the intervals themselves and update them
	// every time we add a number.
	// TreeMap of Java is used in which each entry represents an interval. The key
	// and value are the left and right bounds of an interval. We maintain the
	// intervals in sorted order of the left bound so that when we add a number, we
	// can easily find the interval a number a close to and perform merges if
	// necessary. getIntervals then returns all the entries in the TreeMap.
	// When we insert a value, there are 3 non-trivial cases:
	// 1. There is an interval with right bound of value - 1. In this case, we need
	// to merge this interval and the value by changing the interval's right bound
	// into value.
	// 2. There is an interval with left bound of value + 1. In this case, we need
	// to merge this interval and the value by changing the interval's left bound
	// into value.
	// 3. If both condition 1 and 2 are satisfied. We make a new interval which
	// connects the 2 intervals and replace them with the new one. [1,2],[4,5] + 3.
	// There are 2 trivial cases as well:
	// 1. The value is already in the existing intervals. We do nothing.
	// 2. All other cases, we need to insert a new intervals [value, value].
	// Points:
	// 1. In the 1st case, we're updating the existing interval's entry as we set
	// left to be that interval's key. Key remains same but value (right) differs.
	// 2. In the 2nd case, we remove the old interval and add a new one with the
	// right bound set to the removed interval's right bound and left updated to
	// value. Since key is left bound we must remove the old entry.
	// 3. In the 3rd case, we do both the above steps. We replace the interval on
	// the left (by updating the corresponding right entry from deleted interval's
	// right) and delete the interval on the right.
	// 4. For 2nd trivial case, we didn't modify any interval and [left, right] =
	// [value, value].
	// For getIntervals, we iterate over all the entries in intervals and return
	// them in order.
	// Time complexity - O(logn) for addNum, O(n) for intervals.
	// addNum - in the worst case, we remove 2 entries from the TreeMap and add 1
	// entry, the time taken is O(logn)
	// getIntervals - we iterate all the entries in the TreeMap which is the same as
	// traversing the whole tree, so the time is O(n).
	// Space complexity - O(n), to save all intervals in the TreeMap.
	static class SummaryRangesTreeMap {

		TreeMap<Integer, Integer> map;

		public SummaryRangesTreeMap() {
			map = new TreeMap<>();
		}

		public void addNum(int value) {
			// the left and right represent the bounds of a new interval.
			int left = value, right = value;
			// lowerEntry is the entry with the greatest key (left bound) no larger than
			// value in intervals.
			Map.Entry<Integer, Integer> lowerEntry = map.floorEntry(value); // can't use lowerEntry(value)

			// If lowerEntry exists
			if (lowerEntry != null) {
				// previous is the value or right bound in lowerEntry.
				int previous = lowerEntry.getValue();

				// This is the 1st trivial case, so we return.
				if (previous >= value) {
					return;
				}

				if (previous == value - 1) {
					// We set left to the key (left bound) in lowerEntry. right is already updated
					// with value in 1st line of the method. This is the 1st non trivial case, so
					// we'll prepare a merge.
					// The key is already present in TreeMap. So even if we put it again it'll only
					// update the value for this entry. Hence this update is safe.
					left = lowerEntry.getKey();
				}
			}

			// higherEntry is the entry with the smallest key (left bound) larger than value
			// in intervals.
			Map.Entry<Integer, Integer> higherEntry = map.higherEntry(value); // ceilingEntry(value)

			// If higherEntry exists
			if (higherEntry != null) {
				// And key in it is value + 1, then this is a the 2nd non trivial case.
				if (value + 1 == higherEntry.getKey()) {
					// We set right to the value (right bound) in maxEntry.
					// The key changes to value given by left and hence we need to remove the
					// existing entry with key = left.
					right = higherEntry.getValue();
					// We remove the key = value + 1 or entry.getKey() from intervals
					map.remove(value + 1);
				}
			}

			// We insert the [left, right] into intervals. All cases are covered.
			map.put(left, right);
		}

		public int[][] getIntervals() {
			int n = map.size();
			int[][] intervals = new int[n][2];

			int idx = 0;
			for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
				intervals[idx][0] = entry.getKey();
				intervals[idx][1] = entry.getValue();
				idx++;
			}
			return intervals;
		}
	}

	public static void main(String[] args) {
		System.out.println("Binary Search");
		SummaryRangesBinarySearch rangesBinarySearch = new SummaryRangesBinarySearch();
		int[][] intervals = new int[0][];
		intervals = rangesBinarySearch.getIntervals();
		printStringValue(intervals);
		rangesBinarySearch.addNum(1);
		intervals = rangesBinarySearch.getIntervals();
		printStringValue(intervals);
		rangesBinarySearch.addNum(3);
		intervals = rangesBinarySearch.getIntervals();
		printStringValue(intervals);
		rangesBinarySearch.addNum(7);
		intervals = rangesBinarySearch.getIntervals();
		printStringValue(intervals);
		rangesBinarySearch.addNum(2);
		intervals = rangesBinarySearch.getIntervals();
		printStringValue(intervals);
		rangesBinarySearch.addNum(6);
		intervals = rangesBinarySearch.getIntervals();
		printStringValue(intervals);

		System.out.println("TreeSet");
		intervals = new int[0][];
		SummaryRangesTreeSet rangesTreeSet = new SummaryRangesTreeSet();
		intervals = rangesTreeSet.getIntervals();
		printStringValue(intervals);
		rangesTreeSet.addNum(1);
		intervals = rangesTreeSet.getIntervals();
		printStringValue(intervals);
		rangesTreeSet.addNum(3);
		intervals = rangesTreeSet.getIntervals();
		printStringValue(intervals);
		rangesTreeSet.addNum(7);
		intervals = rangesTreeSet.getIntervals();
		printStringValue(intervals);
		rangesTreeSet.addNum(2);
		intervals = rangesTreeSet.getIntervals();
		printStringValue(intervals);
		rangesTreeSet.addNum(6);
		intervals = rangesTreeSet.getIntervals();
		printStringValue(intervals);

		System.out.println("TreeMap");
		intervals = new int[0][];
		SummaryRangesTreeMap rangesTreeMap = new SummaryRangesTreeMap();
		intervals = rangesTreeMap.getIntervals();
		printStringValue(intervals);
		rangesTreeMap.addNum(1);
		intervals = rangesTreeMap.getIntervals();
		printStringValue(intervals);
		rangesTreeMap.addNum(3);
		intervals = rangesTreeMap.getIntervals();
		printStringValue(intervals);
		rangesTreeMap.addNum(7);
		intervals = rangesTreeMap.getIntervals();
		printStringValue(intervals);
		rangesTreeMap.addNum(2);
		intervals = rangesTreeMap.getIntervals();
		printStringValue(intervals);
		rangesTreeMap.addNum(6);
		intervals = rangesTreeMap.getIntervals();
		printStringValue(intervals);
	}

	private static void printStringValue(int[][] intervals) {
		for (int[] interval : intervals) {
			System.out.print(Arrays.toString(interval));
		}
		System.out.println();
	}

}
