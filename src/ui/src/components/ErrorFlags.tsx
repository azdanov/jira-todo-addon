import Flag, { FlagGroup } from "@atlaskit/flag";
import ErrorIcon from "@atlaskit/icon/core/status-error";
import { token } from "@atlaskit/tokens";
import { useCallback } from "react";

export type ErrorFlag = {
  id: number;
  title: string;
  description: string;
};

type ErrorFlagsProps = {
  flags: ErrorFlag[];
  onDismiss: (id: number) => void;
};

export function ErrorFlags({ flags, onDismiss }: ErrorFlagsProps) {
  const handleDismissed = useCallback(
    (id: string | number) => {
      onDismiss(Number(id));
    },
    [onDismiss],
  );

  return (
    <FlagGroup onDismissed={handleDismissed}>
      {flags.map((flag) => (
        <Flag
          key={flag.id}
          id={flag.id}
          icon={<ErrorIcon label="Error" color={token("color.icon.danger")} />}
          title={flag.title}
          description={flag.description}
          appearance="normal"
          autoDismissSeconds={8}
        />
      ))}
    </FlagGroup>
  );
}
