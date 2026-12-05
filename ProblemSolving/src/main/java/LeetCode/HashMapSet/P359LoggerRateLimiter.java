package LeetCode.HashMapSet;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Set;

/*
 * P359. Logger Rate Limiter - Easy
 * 
 * Design a logger system that receives a stream of messages along with their timestamps. 
 * Each unique message should only be printed at most every 10 seconds (i.e. a message printed 
 * at timestamp t will prevent other identical messages from being printed until timestamp t + 10).
 * 
 * All messages will come in chronological order. Several messages may arrive at the same timestamp.
 * 
 * Implement the Logger class:
 * > Logger() Initializes the logger object.
 * > bool shouldPrintMessage(int timestamp, string message) Returns true if the 
 * message should be printed in the given timestamp, otherwise returns false.
 * 
 * Constraints:
 * > 0 <= timestamp <= 10^9
 * > Every timestamp will be passed in non-decreasing order (chronological order).
 * > 1 <= message.length <= 30
 * > At most 10^4 calls will be made to shouldPrintMessage.
 * 
 * Approach - HashMap, Queue + Set
 */
public class P359LoggerRateLimiter {

	// HashMap
	// One could combine the queue and set data structure into a HashMap (or
	// dictionary), which gives one the capacity of keeping all unique messages as
	// of queue as well as the capacity to quickly evaluate the duplication of
	// messages as of set. We keep a hashmap with the message as key, and its
	// timestamp as the value. The hashmap keeps all the unique messages along with
	// the latest timestamp that the message was printed. If there is an entry in
	// the hashmap witht he message m2 and timestamp 2, then if antoher message m2
	// comes at timestamp 15, we can print the message again as the message m2 was
	// printed 13 seconds before (beyond the buffer window). The timestamp of the
	// message m2 would be updated to 15. If the m2 had arrived within 10 seconds of
	// 1st m2 message, we simply had returned false. Hence, for a new message, the
	// message is eligible to be printed with either of the 2 conditions: 1) We've
	// never seen the message before. 2) We've seen the message before, and it was
	// printed more than 10 seconds ago. In these 2 cases, we update the entry
	// associated with the message in the hashmap, with latest timestamp.
	// We can also separate the cases in blocks for more clarity or combine them for
	// conciseness. The main difference between this approach with hashmap and the
	// previous approach with queue is that in previous approach we do proactive
	// cleaning, i.e. at each invocation of function, we first remove the expired
	// messages. While in this approach, we keep all the messages even when they're
	// expired. This might cause isses, since the memory usage keeps growing over
	// time. Sometimes it's desirable to have the garbage collection property of the
	// previous approach.
	// Time complexity - O(1), as the lookup and update of the hashtable takes a
	// constant time.
	// Space complexity - O(m), where m is the size of all incoming messages. Over
	// the time, the hashmap would have an entry for each unique message that has
	// appeared.
	public static class LoggerRateLimiterMap {

		Map<String, Integer> map;

		public LoggerRateLimiterMap() {
			map = new HashMap<>();
		}

		public boolean shouldPrintMessage(int timestamp, String message) {
			if (map.containsKey(message) && map.get(message) + 10 > timestamp) {
				return false;
			} else {
				map.put(message, timestamp);
				return true;
			}

//			if (map.containsKey(message)) {
//				if (map.get(message) + 10 <= timestamp) {
//					map.put(message, timestamp);
//					return true;
//				} else {
//					return false;
//				}
//			} else {
//				map.put(message, timestamp);
//				return true;
//			}

		}
	}

	// Pair can be here or inside LoggerRateLimiterQueueSet
	// External Pair class does needs static access!
	static class Pair<U, V> {
		U first;
		V second;

		Pair(U first, V second) {
			this.first = first;
			this.second = second;
		}
	}

	// Queue + Set
	// The messages arrive in a chronological order, i.e. the timestamps are
	// monotonically increasing (not strictly). Also it's possible that messages
	// arrive roughly at the same time. This constraint is critical, since it would
	// simplify the task and we can use a Queue instead of PriorityQueue (random).
	// We keep the incoming messages in a queue. Also, to accelerate the check of
	// duplicates, we use a set data structure to index the messages. We'll keep a
	// window of messages in last 10 seconds. Now, for the timestamps
	// [1,3,5,7,9,11,18], just before timestamp = 18, the set contains the
	// timestamps [5,7,9,11]. With arrival of timestamp 18, the timestamps 5 and 7
	// will go beyond the time window of 10 seconds so we need to invalidate them.
	// Algorithm:
	// We use the queue as a sort of sliding window to keep all the printable
	// messages in certain time frame (10 seconds).
	// At the arrival of each incoming message, it comes with a timestamp which
	// implies the evolution of the sliding window. Therefore, we should first
	// invalidate those expired messages in the queue.
	// The queue and set must be in sync with each other, we would remove those
	// expired messages from the message set.
	// After updating the message queue and set, we check if there is any duplicate
	// for the incoming message. If there is no duplicate we add the message to the
	// queue as well as the set and return true, else we return false due to 10
	// seconds message queue must be having the message already.
	// Now the set is not mandatory for duplicate check as one can iterate over the
	// queue but it may take lot of time if there is a burst of messages within last
	// 10 seconds.
	// If the messages were not chronologically ordered then we would have to
	// iterate through the entire queue to remove the expired messages. Or we use a
	// sorted queue such as Priority Queue to keep the messages.
	// Time complexity - O(1), Amortized O(1) per call. While in the worst case a
	// single call might remove upto N obsolete messages from the queue (N = number
	// of messages in the queue), each message is added or removed at most once. So
	// over multiple calls, the total work is linear, and the average (amortized)
	// cost per call remains constant.
	// Space complexity - O(N), where n is the size of the queue. We use queue and a
	// set for storing upcoming messages. So the upper bound of space is 2N in case
	// there are no duplicates.
	public static class LoggerRateLimiterQueueSet {

		// Pair can be here or outside
		// Internal Pair class doesn't need any static
		class Pair<U, V> {
			U first;
			V second;

			Pair(U first, V second) {
				this.first = first;
				this.second = second;
			}
		}

		LinkedList<Pair<String, Integer>> messageQueue;
		Set<String> messageSet;

		public LoggerRateLimiterQueueSet() {
			messageQueue = new LinkedList<>();
			messageSet = new HashSet<>();
		}

		public boolean shouldPrintMessage(int timestamp, String message) {
			// Clean up message queue and set
//			while (messageQueue.size() > 0) {
//				Pair<String, Integer> head = messageQueue.getFirst();
//				if (timestamp - head.second >= 10) {
//					messageQueue.removeFirst();
//					messageSet.remove(head.first);
//				} else {
//					break;
//				}
//			}

			while (!messageQueue.isEmpty() && messageQueue.getFirst().second + 10 <= timestamp) {
				messageSet.remove(messageQueue.getFirst().first);
				messageQueue.removeFirst();
			}

			if (!messageSet.contains(message)) {
				messageQueue.addLast(new Pair<String, Integer>(message, timestamp));
				messageSet.add(message);
				return true;
			} else {
				return false;
			}
		}

	}

	public static void main(String[] args) {
		LoggerRateLimiterMap map = new LoggerRateLimiterMap();
		System.out.println("With map");
		System.out.println(map.shouldPrintMessage(1, "foo"));
		System.out.println(map.shouldPrintMessage(2, "bar"));
		System.out.println(map.shouldPrintMessage(3, "foo"));
		System.out.println(map.shouldPrintMessage(8, "bar"));
		System.out.println(map.shouldPrintMessage(10, "foo"));
		System.out.println(map.shouldPrintMessage(11, "foo"));

		LoggerRateLimiterQueueSet queue = new LoggerRateLimiterQueueSet();
		System.out.println("With queue + set");
		System.out.println(queue.shouldPrintMessage(1, "foo"));
		System.out.println(queue.shouldPrintMessage(2, "bar"));
		System.out.println(queue.shouldPrintMessage(3, "foo"));
		System.out.println(queue.shouldPrintMessage(8, "bar"));
		System.out.println(queue.shouldPrintMessage(10, "foo"));
		System.out.println(queue.shouldPrintMessage(11, "foo"));

	}

}
