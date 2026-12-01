package LeetCode.Intervals;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/*
 * P253. Meeting Rooms II - Medium
 * 
 * Given an array of meeting time intervals intervals where intervals[i] = [starti, endi], 
 * return the minimum number of conference rooms required.
 * 
 * Approach - Heap: PriorityQueue, Sorting
 */
public class P253MeetingRoomsII {

	public static void main(String[] args) {
//		int[][] intervals = { { 0, 30 }, { 5, 10 }, { 15, 20 } };
//		int[][] intervals = { { 7, 10 }, { 2, 4 } };
//		int[][] intervals = { { 0, 30 }, { 5, 10 }, { 15, 20 }, { 0, 40 }, { 50, 60 } };
		int[][] intervals = { { 5, 8 }, { 6, 8 } };

		int minRoomsSort = minMeetingRoomsSort(intervals);
		System.out.println("Sort: The minimum number of meeting rooms needed is: " + minRoomsSort);

		int minRoomsHeap = minMeetingRoomsHeap(intervals);
		System.out.println("Heap: The minimum number of meeting rooms needed is: " + minRoomsHeap);

		int minRoomsHeapAlt = minMeetingRoomsHeapAlt(intervals);
		System.out.println("Heap Alt: The minimum number of meeting rooms needed is: " + minRoomsHeapAlt);

	}

	// Chronological Ordering: Sorting separately + 2 Pointers
	// The meeting timings given to us define a chronological order of events
	// throughout the day. The given start and end timings for the meetings help us
	// define this ordering. We arrange the meetings according to their start times
	// to know the natural order of meetings throughout the day but we need to know
	// the duration as well. We need the meetings sorted by their end times as well
	// as an ending event tells: 1. there was a start event and 2. A previously
	// occupied room is now free.
	// A meeting is defined by its start and end times. But for this algo, we need
	// to treat the start and end times individually. This makes the identity of a
	// meeting go away. This is fine as: When we encounter an ending event, it means
	// that some meeting that started earlier has ended now. We are not concerned
	// with which meeting has ended. All we need is that some meeting ended which
	// made a room available.
	// Algo:
	// We separate the start time and end times in separate arrays. We sort the
	// start times and end time separately. This will mess up the original
	// correspondence of start times and end times. They will be treated
	// individually now. We take 2 pointers i and j for start and end pointer. The
	// start pointer iterates over all the meetings and the end pointer helps one
	// track if any meeting has ended and if we can reuse a room.
	// When we have a meeting given by i, we check if the start timing is greater
	// than or equal to >= the meeting pointed to by j. If this is the case then
	// that would mean some meeting has ended by the time the meeting at i had to
	// start. This allows us to reuse on of the rooms, otherwise we've to allocate a
	// new room. If the meeting has indeed ended, or start[i] >= end[j], we
	// increment j. We repeat this until i processes all of the meetings.
	// Time complexity - O(nlogn), as we sort the start and end times which takes
	// O(nlogn) time and then we compute usedRooms by iterating n elements
	// Space complexity - O(n), for storing the start and end times separately.
	private static int minMeetingRoomsSort(int[][] intervals) {
		int n = intervals.length;

		int[] start = new int[n];
		int[] end = new int[n];

		for (int i = 0; i < n; i++) {
			start[i] = intervals[i][0];
			end[i] = intervals[i][1];
		}

		// Sort the intervals by start times
		Arrays.sort(start);
		// Sort the intervals by end times
		Arrays.sort(end);

		// 2 pointers in the algorithm, i and j
		int i = 0, j = 0;

		// Tracks the max number of rooms used.
		int usedRooms = 0;

		// We iterate over intervals
		while (i < n) {
			// If there is a meeting that has ended by the time the meeting at i starts.
			if (start[i] >= end[j]) {
				j++;
			} else {
				// If no room became free, the it would increase the usedRooms
				usedRooms++;
			}
			i++;
		}

		return usedRooms;
	}

	// Priority Queue: Sorting + Min Heap
	// We handle the rooms in a sorted order instead of random so that the meetings
	// scheduled early are chosen first. We sort the intervals in ascending order of
	// start time. Now we allocate the 1st meeting room. For 2nd room we check if
	// the 1st meeting has ended or not. If it has ended we can reuse that meeting
	// room. If the 1st meeting has not ended we need to allocate another meeting
	// room. If there are meeting times in sorted order of their start time as:
	// (1,10), (3,19), (10,2), we allocate 1 meeting room for meeting# 1 and then
	// 2nd meeting room for (3, 19) and for 3rd meeting we can allocate room #1 as
	// the meeting in this room has just been finished. This will not count as a
	// collision. We reuse an existing room and did not have to allocate a new one.
	// The total number of meeting rooms needed is 2. Sorting is easy.
	// We need to efficiently find if a room is available or not? At any point in
	// time we can have multiple rooms which can be occupied. The naive way to
	// iterate on all the occupied rooms and check if one is available when we have
	// a new meeting at hand.
	// Now, a better way is to make use of a PriorityQueues or the Min-Heap data
	// structures. We keep all the rooms' end time (as key) in min heap. Every time
	// we want to check if any room is free or not, simply check the topmost element
	// of the min heap as that would be the room that gets free the earliest out of
	// all the other rooms currently occupied.
	// If the room we extracted from the top of the min heap isn't free, then no
	// other room is. We can save time by simply allocating a new room.
	// After processing all the meetings, the size of the heap is the number of
	// rooms allocated. This is also the minimum number of rooms needed to
	// accomodate all the meetings.
	// Time complexity - O(nlogn), sorting intervals array takes O(nlogn) time.
	// For min-heap, in the worst case, all n meetings will collide with each other.
	// In any case we've n add operations on the heap. In the worst case we will
	// have N extract-min operations as well. The time taken is O(nlogn) as
	// extract-min operation on a heap takes O(nlogn).
	// Space complexity - O(n), because we construct the min-heap which can have max
	// n elements in the worst case.
	public static int minMeetingRoomsHeap(int[][] intervals) {
		int n = intervals.length;

		// Sort the intervals by start time
//		Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));

		Arrays.sort(intervals, new Comparator<int[]>() {
			public int compare(final int[] a, final int[] b) {
				return a[0] - b[0];
			}
		});

		// Min Heap
		// Min Heap is default so no need of (a, b) -> Integer.compare(a, b) inside the
		// constructor.
//		PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> Integer.compare(a, b));

		PriorityQueue<Integer> pq = new PriorityQueue<>(new Comparator<Integer>() {
			public int compare(Integer a, Integer b) {
				return a - b;
			}
		});

		// Add the 1st meeting
		pq.add(intervals[0][1]);

		// Iterate over remaining intervals
		for (int i = 1; i < n; i++) {
			// If the room due to free up the earliest is free, then remove that room (end
			// time) so that current room (end time) can be assigned)
			if (pq.peek() <= intervals[i][0]) {
				pq.poll();
			}

			// We assign a new room (end time).
			pq.offer(intervals[i][1]);
		}

		// The heap size at the end tell us the min number of rooms needed for all the
		// meetings.
		return pq.size();
	}

	private static int minMeetingRoomsHeapAlt(int[][] intervals) {
		int n = intervals.length;

		Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));

		PriorityQueue<Integer> pq = new PriorityQueue<Integer>();

		for (int i = 0; i < n; i++) {
			if (!pq.isEmpty() && pq.peek() <= intervals[i][0]) {
				pq.poll();
			}

			pq.offer(intervals[i][1]);
		}

		return pq.size();
	}
}
