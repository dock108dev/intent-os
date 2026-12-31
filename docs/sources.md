# Connected catch-up decisions

For [#19](https://github.com/dock108dev/intent-os/issues/19), keep both Home demos synthetic. Mike owns any external access, integration or spend. No accounts or feeds were queried.

Reviewed the vendors’ current public SDK documentation on 2026-12-31. The SportsDataIO SDK snapshot dates to October 2025 and Meta’s to December 2026. The developer portals returned HTTP 403 from this environment. The SDKs establish request shapes. Live support, contract terms and app approval need separate confirmation.

## Yankees · Defer live display

[SportsDataIO’s MLB client][pbp] documents a plausible route. Resolve the game ID with [GamesByDate][scores], then `GET /v3/mlb/pbp/json/PlayByPlay/{gameid}` for live and final plays. Its [subscription key][auth] would need MLB scores and play-by-play entitlements. Eligibility for this app is unknown. No fan login or prior-visit field appears in these requests.

- Reconcile [game totals, outs and runners][game] with ordered [plays][play]. Runs are per play. Use game ID and PlayID, sort by PlayNumber and detect content revisions. `Updated` is an Eastern-time database update. It cannot establish when the play occurred or when someone saw it.
- The delta endpoint covers changes within a lookback. After a gap recheck the full game, including corrections. Missing fields, unexplained score changes or uncertain freshness should produce “Score updated at 9:04 PM. Some plays could not be verified.” Full coverage, correction timing and delivery delay remain unknown.
- Require written rights for laptop display, descriptions, derived summaries, attribution, territories and any offline storage. Omit branding and media pending separate rights. Pricing, polling limits, permitted retention and termination deadlines are unknown. Before proceeding, check the [MLB API reference][plan] and obtain a quote and written terms. On revocation stop access and withdraw cached displays. Purge data under the agreed deletion rules.

## Instagram · Narrow to participating publishers

Offer a digest only for professional accounts that explicitly opt in. Defer the personal home-feed promise. Meta’s [Page field][page] links an Instagram business account. Its [media request][media] supports `GET /{ig-user-id}/media` with `since` and `until`. [Media fields][fields] include ID, timestamp, caption and permalink. These interfaces establish neither access to all followed accounts nor a viewer’s last visit or read status.

- For the [Facebook Login route][login], verify Page linkage, account roles, Business app eligibility, token type and App Review for each publisher. Candidate permissions to confirm are `instagram_basic`, `pages_read_engagement` and, for Page discovery, `pages_show_list`. The exact minimum is unverified. Exclude personal feeds, Stories, messages and recommendations.
- Follow [pagination][cursor] for every selected account. A cursor alone does not prove another page exists. A cap, timeout, throttle or revoked grant leaves coverage incomplete. Say “Three of four selected accounts were available. One could not be checked.”
- The [SDK license][license] covers software. Confirm summary, attribution, link and redisplay rights under [Meta’s terms][terms] before showing content. [Meta’s app checks][checks] cover review, throttling and a deletion URL. Exact quota, publication lag, price, retention period and deletion deadline remain unknown. On disconnect or revocation stop fetching, remove tokens and suppress cached content. Handle deletion requests across posts, summaries, indexes and local history. Verify deletion before rollout.

## What Home can promise

Use “Since 6:30 PM” or local review history for that account and group or game. Acknowledging in Home affects only the displayed revisions on this device. Fresh checks require authorized connectivity. Allow only dated snapshots offline where retention is permitted and access remains valid. Otherwise show unavailable. Keep [offline laptop control and local inference](https://github.com/dock108dev/intent-os/issues/4) independent.

[pbp]: https://github.com/fantasydata/fantasydata-api-csharp/blob/407960724cbfa9ca387e0056a448d77d081abe78/FantasyData.Api.Client/Clients/MLB/MLBv3PlayByPlay.cs#L8-L77
[scores]: https://github.com/fantasydata/fantasydata-api-csharp/blob/407960724cbfa9ca387e0056a448d77d081abe78/FantasyData.Api.Client/Clients/MLB/MLBv3Scores.cs#L51-L70
[auth]: https://github.com/fantasydata/fantasydata-api-csharp/blob/407960724cbfa9ca387e0056a448d77d081abe78/FantasyData.Api.Client/Clients/BaseClient.cs#L39-L54
[game]: https://github.com/fantasydata/fantasydata-api-csharp/blob/407960724cbfa9ca387e0056a448d77d081abe78/FantasyData.Api.Client/Model/MLB/Game.cs#L107-L359
[play]: https://github.com/fantasydata/fantasydata-api-csharp/blob/407960724cbfa9ca387e0056a448d77d081abe78/FantasyData.Api.Client/Model/MLB/Play.cs#L9-L268
[plan]: https://sportsdata.io/developers/api-documentation/mlb
[page]: https://github.com/meta/facebook-python-business-sdk/blob/71a8e11d4c46c961f6b41a9391dc885258252eaa/facebook_business/adobjects/page.py#L94
[media]: https://github.com/meta/facebook-python-business-sdk/blob/71a8e11d4c46c961f6b41a9391dc885258252eaa/facebook_business/adobjects/iguser.py#L996-L1014
[fields]: https://github.com/meta/facebook-python-business-sdk/blob/71a8e11d4c46c961f6b41a9391dc885258252eaa/facebook_business/adobjects/igmedia.py#L30-L71
[cursor]: https://github.com/meta/facebook-python-business-sdk/blob/71a8e11d4c46c961f6b41a9391dc885258252eaa/facebook_business/api.py#L851-L857
[license]: https://github.com/meta/facebook-python-business-sdk/blob/71a8e11d4c46c961f6b41a9391dc885258252eaa/LICENSE
[checks]: https://github.com/meta/agentic-tools/blob/1af31888890275e414bba05c5e5965764d5be9d9/plugins/devtools/skills/app-health-check/SKILL.md#L30-L59
[terms]: https://developers.facebook.com/terms/
[login]: https://developers.facebook.com/docs/instagram-platform/instagram-api-with-facebook-login/
