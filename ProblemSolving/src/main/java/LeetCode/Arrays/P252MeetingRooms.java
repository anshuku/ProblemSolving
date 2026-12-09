package LeetCode.Arrays;

import java.util.Arrays;
import java.util.Comparator;

/*
 * P252. Meeting Rooms - Easy
 * 
 * You are given an array of meeting times intervals where intervals[i] = [starti, endi].
 * 
 * A person can attend all meetings if no two meeting intervals overlap. 
 * Meetings ending at time t and starting at time t do not overlap.
 * 
 * ​​​​​​​Return true if a person can attend all meetings. Otherwise, return false.
 * 
 * Approach - Sorting
 */
public class P252MeetingRooms {

	public static void main(String[] args) {

		int[][] intervals = { { 0, 30 }, { 5, 10 }, { 15, 20 } };
//		int[][] intervals = { { 7, 10 }, { 2, 4 } };

		boolean canAttendSort = canAttendMeetingsSort(intervals);
		System.out.println("Sort: The person can attend all meetings: " + canAttendSort);

		boolean canAttendBruteForce = canAttendMeetingsBruteForce(intervals);
		System.out.println("Brute Force: The person can attend all meetings: " + canAttendBruteForce);
	}

	// Brute force
	// We compare every 2 meetings in the array, and see if they conflict with each
	// other (i.e. if they overlap). 2 meetings overlap if one of them starts while
	// the other is still taking place.
	// Time complexity - O(n^2)
	// Space complexity - O(1)
	private static boolean canAttendMeetingsBruteForce(int[][] intervals) {
		int n = intervals.length;

		for (int i = 0; i < n; i++) {
			for (int j = i + 1; j < n; j++) {
				if (overlap1(intervals[i], intervals[j])) {
					return false;
				}
			}
		}
		return true;
	}

	private static boolean overlap1(int[] interval1, int[] interval2) {
		// For 2 non-overlapping meetings, the earlier meeting ends before the later
		// meeting begins. Or the minimum end time of the 2 meetings (which is the end
		// time of earlier meeting) is smaller than or equal to the maximum start time
		// of the 2 meetings (which is the start time of the later meeting).
		return Math.min(interval1[1], interval2[1]) > Math.max(interval1[0], interval2[0]);
	}

	private static boolean overlap2(int[] interval1, int[] interval2) {
		return (interval1[0] >= interval2[0] && interval1[0] < interval2[1])
				|| (interval2[0] >= interval1[0] && interval2[0] < interval1[1]);
	}

	// Sorting
	// We sort the meetings by the starting time. Then, we go through the meetings
	// one by one and make sure that each meeting ends before the next one starts.
	// Time complexity - O(nlogn), for sorting.
	// Space complexity - O(logn), for space used by sorting, Arrays.sort() is
	// implemented using a variant of the Quick Sort algorithm which has a space
	// complexity of O(logn) for sorting an array.
	public static boolean canAttendMeetingsSort(int[][] intervals) {
		int n = intervals.length;

		Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));
//		Arrays.sort(intervals, Comparator.comparingInt(a -> a[0])); // slower

		for (int i = 1; i < n; i++) {
			// Alternate condition:
			if (intervals[i][0] < intervals[i - 1][1]) {
				return false;
			}
		}

		return true;
	}

}
