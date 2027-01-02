from collections import Counter

from pipeline.stays import pair


def intake(time, system="old", condition="Normal"):
    return {"time": time, "type": "Stray", "condition": condition, "place": None, "system": system}


def outcome(time, kind="Adoption", start=None):
    return {"time": time, "type": kind, "subtype": None, "intakeTime": start}


def dates(stays):
    return [(stay["intakeDate"][:10], (stay["outcomeDate"] or "open")[:10]) for stay in stays]


def test_two_visits_give_two_stays():
    stays = pair([intake("2020-01-01T10:00:00Z"), intake("2021-01-01T10:00:00Z")],
                 [outcome("2020-01-05T10:00:00Z"), outcome("2021-01-09T10:00:00Z")], Counter())
    assert dates(stays) == [("2020-01-01", "2020-01-05"), ("2021-01-01", "2021-01-09")]


def test_only_the_new_system_can_leave_a_stay_open():
    assert dates(pair([intake("2026-12-01T10:00:00Z", "new")], [], Counter())) == [("2026-12-01", "open")]
    assert pair([intake("2025-04-01T10:00:00Z")], [], Counter()) == []


def test_outcome_without_intake_is_left_out():
    assert pair([], [outcome("2013-10-02T10:00:00Z")], Counter()) == []


def test_missing_intake_is_taken_from_the_new_outcome_row():
    stays = pair([], [outcome("2025-06-01T10:00:00Z", start="2025-04-20T10:00:00Z")], Counter())
    assert dates(stays) == [("2025-04-20", "2025-06-01")]


def test_dead_on_arrival_is_not_a_stay():
    assert pair([intake("2020-01-01T10:00:00Z")], [outcome("2020-01-01T11:00:00Z", "Dead on arrival")], Counter()) == []
